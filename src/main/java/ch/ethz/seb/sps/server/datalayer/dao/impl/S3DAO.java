package ch.ethz.seb.sps.server.datalayer.dao.impl;

import ch.ethz.seb.sps.server.ServiceInitEvent;
import ch.ethz.seb.sps.utils.Constants;
import ch.ethz.seb.sps.utils.Result;
import io.minio.*;
import io.minio.messages.DeleteRequest;
import io.minio.messages.DeleteResult;
import io.minio.messages.LifecycleConfiguration;
import io.minio.messages.ListAllMyBucketsResult;
import okhttp3.OkHttpClient;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.context.annotation.Lazy;
import org.springframework.context.event.EventListener;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.security.KeyStore;
import java.security.cert.CertificateFactory;
import java.security.cert.X509Certificate;
import java.util.*;


@Lazy
@Service
@ConditionalOnExpression("'${sps.data.store.adapter}'.equals('S3_RDBMS')")
public class S3DAO {

    private static final Logger log = LoggerFactory.getLogger(S3DAO.class);
    public static final Logger INIT_LOGGER = LoggerFactory.getLogger("SERVICE_INIT");

    private final Environment environment;

    private MinioClient minioClient;

    private String BUCKET_NAME;

    private final byte[] NULL_BYTE_ARRAY;

    public S3DAO(final Environment environment) {
        this.environment = environment;
        NULL_BYTE_ARRAY = new byte[10000];
        Arrays.fill(NULL_BYTE_ARRAY, (byte) 0);
    }

    @EventListener(ServiceInitEvent.class)
    public void init() throws Exception {

        BUCKET_NAME = this.environment.getProperty("sps.s3.bucketName", "sps.s3.defaultBucketName");
        this.minioClient = createMinioClient();

        printAllBucketsInService();

        if(!isBucketExisting()){
            createBucket();
        }
    }

    public static String getScreenshotId(final String sessionUUID, final Long screenShotPK) {
        if (sessionUUID == null || screenShotPK == null) {
            throw new RuntimeException("Failed to construct screenshot ID from: " + sessionUUID + " and " + screenShotPK);
        }
        return sessionUUID + Constants.UNDERLINE + screenShotPK;
    }

    public Result<InputStream> getItem(final String sessionUUID, final Long pk) {
        return Result.tryCatch(() ->
                this.minioClient.getObject(
                        GetObjectArgs
                                .builder()
                                .bucket(BUCKET_NAME)
                                .object(getScreenshotId(sessionUUID, pk))
                                .build())
        );
    }

    public Result<ObjectWriteResponse> uploadItem(
            final ByteArrayInputStream screenshotInputStream,
            final String sessionUUID,
            final Long pk){

        return Result.tryCatch(() ->
                this.minioClient.putObject(
                        PutObjectArgs.builder()
                                .bucket(BUCKET_NAME)
                                .object(getScreenshotId(sessionUUID, pk))
                                .stream(screenshotInputStream, (long) screenshotInputStream.available(), -1L)
                                .build())
        );
    }

    public Result<ObjectWriteResponse> uploadItemBatch(final List<SnowballObject> batchItems){
        return Result.tryCatch(() ->
                this.minioClient.uploadSnowballObjects(
                        UploadSnowballObjectsArgs
                                .builder()
                                .bucket(BUCKET_NAME)
                                .objects(batchItems)
                                .build())
        );
    }

    public Set<Long> deleteItemBatch(
            final List<DeleteRequest.Object> batchItems,
            final Map<String, Long> objectMap)  {

        final Set<Long> errors = new HashSet<>();

        final Iterable<io.minio.Result<DeleteResult.Error>> results = minioClient.removeObjects(
                RemoveObjectsArgs
                        .builder()
                        .bucket(BUCKET_NAME)
                        .objects(batchItems)
                        .build());

        for (io.minio.Result<DeleteResult.Error> result : results) {
            try {
                DeleteResult.Error error = result.get();
                log.warn("Error in deleting object {}, {}", error.objectName(), error.message());

                // extract the PK from Object name to track errors
                final Long pk = objectMap.get(error.objectName());
                if (pk != null) {
                    errors.add(pk);
                } else {
                    log.warn("Unhandled single S3 screenshot deletion error, PK not found for: {}", error);
                }

            } catch (Exception e) {
                log.warn("Unexpected overall Error in deleting object on S3. Skip deletion for all objects. Cause: {}", e.getMessage());
                return new HashSet<>(objectMap.values());
            }
        }

        return errors;
    }

    public Result<Long> secureDeleteItem(final String sessionUUID, final Long pk) {
        return Result.tryCatch(() -> {
            // fist override the image
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(NULL_BYTE_ARRAY);
            this.minioClient.putObject(
                    PutObjectArgs.builder()
                            .bucket(BUCKET_NAME)
                            .object(sessionUUID + Constants.UNDERLINE + pk)
                            .stream(byteArrayInputStream, (long) byteArrayInputStream.available(), -1L)
                            .build());

            // then delete it
            minioClient.removeObject(
                    RemoveObjectArgs.builder()
                            .bucket(BUCKET_NAME)
                            .object(sessionUUID + Constants.UNDERLINE + pk)
                            .build()
            );

            return pk;
        });
    }

    private boolean isBucketExisting() throws Exception {
        try{
            return this.minioClient.bucketExists(
                    BucketExistsArgs
                            .builder()
                            .bucket(BUCKET_NAME)
                            .build());

        }catch(Exception e){
            throw new Exception("Could not retrieve status of bucket: " + BUCKET_NAME, e);
        }
    }

    private void createBucket() throws Exception {
        try{
            this.minioClient.makeBucket(
                    MakeBucketArgs
                            .builder()
                            .bucket(BUCKET_NAME)
                            .region("HAD")
                            .build());

            log.info("Bucket {} created successfully", BUCKET_NAME);

        }catch(Exception e){
            throw new Exception("Failed to create bucket: " + BUCKET_NAME, e);
        }
    }

    private void printAllBucketsInService(){
        try{
            List<ListAllMyBucketsResult.Bucket> bucketList = this.minioClient.listBuckets();
            INIT_LOGGER.info("**************S3 Buckets**************");
            for (ListAllMyBucketsResult.Bucket bucket : bucketList) {
                INIT_LOGGER.info("Bucket: " + bucket.creationDate() + ", " + bucket.name());
            }
            INIT_LOGGER.info("**************************************");

        }catch(Exception e){
            INIT_LOGGER.error(" ---> Error printing buckets in S3 service {}", e.getMessage());
        }

    }

    private void getBucketLifecycle(){
        try{
            LifecycleConfiguration config =
                    minioClient.getBucketLifecycle(
                            GetBucketLifecycleArgs.builder().bucket(BUCKET_NAME).build());

        }catch(Exception e){
            log.error("");
        }
    }

    private MinioClient createMinioClient() throws Exception {
        if(this.environment.getProperty("sps.s3.tls.cert") == null){
            return MinioClient.builder()
                    .endpoint(this.environment.getRequiredProperty("sps.s3.endpointUrl"))
                    .credentials(
                            this.environment.getRequiredProperty("sps.s3.accessKey"),
                            this.environment.getRequiredProperty("sps.s3.secretKey")
                    )
                    .build();
        }

        return MinioClient.builder()
                .endpoint(this.environment.getRequiredProperty("sps.s3.endpointUrl"))
                .credentials(
                        this.environment.getRequiredProperty("sps.s3.accessKey"),
                        this.environment.getRequiredProperty("sps.s3.secretKey")
                )
                .httpClient(createOkHttpClientWithCert())
                .build();
    }

    private OkHttpClient createOkHttpClientWithCert() throws Exception {

        final String pemCert = this.environment.getProperty("sps.s3.tls.cert");

        if (StringUtils.isNotBlank(pemCert)) {

            // Convert PEM string to X509Certificate
            CertificateFactory cf = CertificateFactory.getInstance("X.509");
            X509Certificate cert = (X509Certificate) cf.generateCertificate(new ByteArrayInputStream(pemCert.getBytes()));

            // Create a KeyStore and load the certificate
            KeyStore keyStore = KeyStore.getInstance(KeyStore.getDefaultType());
            keyStore.load(null, null);
            keyStore.setCertificateEntry("custom-cert", cert);

            // Initialize TrustManager with the KeyStore
            TrustManagerFactory tmf = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
            tmf.init(keyStore);

            // Set up SSLContext using the TrustManager
            SSLContext sslContext = SSLContext.getInstance("TLS");
            sslContext.init(null, tmf.getTrustManagers(), new java.security.SecureRandom());

            // Return the OkHttpClient with SSLContext configured
            return new OkHttpClient.Builder()
                    .sslSocketFactory(sslContext.getSocketFactory(), (X509TrustManager) tmf.getTrustManagers()[0])
                    .build();
        } else {
            log.info("There is no certificate detected for S3 binding. Try without...");
            return new OkHttpClient.Builder().build();
        }
    }
}