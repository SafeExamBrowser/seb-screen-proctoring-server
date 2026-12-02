/*
 * Copyright (c) 2024 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.server.servicelayer.impl;

import java.util.Collection;

import ch.ethz.seb.sps.domain.model.service.Exam;
import ch.ethz.seb.sps.domain.model.user.ServerUser;
import ch.ethz.seb.sps.server.datalayer.batis.model.ScreenshotDataRecord;
import ch.ethz.seb.sps.server.datalayer.dao.*;
import ch.ethz.seb.sps.server.servicelayer.SessionCipher;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import ch.ethz.seb.sps.domain.model.service.Group;
import ch.ethz.seb.sps.domain.model.service.Session;
import ch.ethz.seb.sps.utils.Result;

@Lazy
@Component
public class ProctoringCacheService {

    private static final Logger log = LoggerFactory.getLogger(ProctoringCacheService.class);

    /** Active group caches */
    public static final String ACTIVE_GROUP_CACHE = "ACTIVE_GROUP_CACHE";

    /** Group cache for access checks. This also contains inactive groups */
    public static final String ACCESS_GROUP_CACHE = "ACCESS_GROUP_CACHE";

    /** Active session token cache. Tokens per active group */
    public static final String SESSION_TOKENS_CACHE = "SESSION_TOKENS_CACHE";

    /** Total session count cache. */
    public static final String SESSION_SCREENSHOT_DATA_CACHE = "SESSION_SCREENSHOT_DATA_CACHE";

    /** Active session cache. */
    public static final String ACTIVE_SESSION_CACHE = "ACTIVE_SESSION_CACHE";

    public static final String SESSION_CIPHER_CACHE = "SESSION_CIPHER_CACHE";

    /** Total session count cache. */
    public static final String TOTAL_SESSION_COUNT = "TOTAL_SESSION_COUNT_CACHE";

    public static final String SERVER_USER_CACHE = "SERVER_USER_CACHE";

    public static final String PROCTORING_EXAM_CACHE = "PROCTORING_EXAM_CACHE";

    private final ScreenshotDataDAO screenshotDataDAO;
    private final SessionDAO sessionDAO;
    private final GroupDAO groupDAO;
    private final UserDAO userDAO;
    private final ExamDAO examDAO;

    public ProctoringCacheService(
            final ScreenshotDataDAO screenshotDataDAO,
            final SessionDAO sessionDAO,
            final GroupDAO groupDAO,
            final UserDAO userDAO,
            final ExamDAO examDAO) {
        
        this.screenshotDataDAO = screenshotDataDAO;
        this.sessionDAO = sessionDAO;
        this.groupDAO = groupDAO;
        this.userDAO = userDAO;
        this.examDAO = examDAO;
    }

    @Cacheable(
            cacheNames = ACTIVE_GROUP_CACHE,
            key = "#groupUUID",
            unless = "#result == null")
    public Group getActiveGroup(final String groupUUID) {
        final Result<Group> groupResult = this.groupDAO.byModelId(groupUUID);
        if (groupResult.hasError()) {
            log.error("Failed to load active group: {}", groupUUID, groupResult.getError());
            return null;
        } else {
            final Group group = groupResult.get();
            if (group != null && group.terminationTime != null) {
                log.warn("Group: {} is not active anymore. Skip caching", group.name);
                return null;
            }
            return group;
        }
    }

    @CacheEvict(
            cacheNames = { ACTIVE_GROUP_CACHE, SESSION_TOKENS_CACHE, TOTAL_SESSION_COUNT },
            key = "#groupUUID")
    public void evictActiveGroup(final String groupUUID) {
        if (log.isTraceEnabled()) {
            log.trace("Eviction of running group from cache: {}", groupUUID);
        }
    }

    @Cacheable(
            cacheNames = ACCESS_GROUP_CACHE,
            key = "#groupPK",
            unless = "#result == null")
    public Group getGroup(final Long groupPK) {
        final Result<Group> groupResult = this.groupDAO.byPK(groupPK);
        if (groupResult.hasError()) {
            log.error("Failed to load group: {}", groupPK, groupResult.getError());
            return null;
        } else {
            return groupResult.get();
        }
    }

    @CacheEvict(
            cacheNames = { ACCESS_GROUP_CACHE },
            key = "#groupPK")
    public void evictGroup(final Long groupPK) {
        if (log.isTraceEnabled()) {
            log.trace("Eviction of group for access checks from cache: {}", groupPK);
        }
    }


    @Cacheable(
            cacheNames = SESSION_TOKENS_CACHE,
            key = "#groupUUID",
            unless = "#result == null")
    public Collection<String> getLiveSessionTokens(final String groupUUID) {

        final Result<Collection<String>> liveSessions = this.sessionDAO
                .allLiveSessionUUIDsByGroupId(groupDAO.modelIdToPK(groupUUID));

        if (liveSessions.hasError()) {
            log.error("Failed to load live sessions for group: {}", groupUUID, liveSessions.getError());
            return null;
        } else {
            return liveSessions.get();
        }
    }

    @CacheEvict(
            cacheNames = { SESSION_TOKENS_CACHE, TOTAL_SESSION_COUNT },
            key = "#groupUUID")
    public void evictSessionTokens(final String groupUUID) {
        if (log.isTraceEnabled()) {
            log.trace("Eviction of group based session tokens from cache, group: {}", groupUUID);
        }
    }

    @Cacheable(
            cacheNames = ACTIVE_SESSION_CACHE,
            key = "#sessionUUID",
            unless = "#result == null")
    public Session getSession(final String sessionUUID) {
        return this.sessionDAO
                .byModelId(sessionUUID)
                .getOr(null);
    }

    @CacheEvict(
            cacheNames = ACTIVE_SESSION_CACHE,
            key = "#sessionUUID")
    public void evictSession(final String sessionUUID) {
        if (log.isTraceEnabled()) {
            log.trace("Eviction of session from cache, sessionUUID: {}", sessionUUID);
        }
    }

    @Cacheable(
            cacheNames = SESSION_CIPHER_CACHE,
            key = "#sessionUUID",
            unless = "#result == null")
    public SessionCipher getSessionCipher(final String sessionUUID) throws Exception {
        return sessionDAO.getSessionCipher(sessionUUID);
    }

    @CacheEvict(
            cacheNames = SESSION_CIPHER_CACHE,
            key = "#sessionUUID")
    public void evictSessionCipher(final String sessionUUID) {
        if (log.isTraceEnabled()) {
            log.trace("Eviction of session cipher data from cache, sessionUUID: {}", sessionUUID);
        }
    }

    @Cacheable(
            cacheNames = TOTAL_SESSION_COUNT,
            key = "#groupUUID",
            unless = "#result == null")
    public Integer getTotalSessionCount(final String groupUUID, final Long groupId) {
        Result<Long> result = sessionDAO.allSessionCount(groupId);

        final Exception error = result.getError();
        if (error != null) {
            log.warn("Failed to get total session count for group: {} cause: {}", groupId, error.getMessage());
        }
        
        return result.map(Long::intValue).getOr(null);
    }

    @Cacheable(
            cacheNames = SESSION_SCREENSHOT_DATA_CACHE,
            key = "#sessionUUID",
            unless = "#result == null")
    public SessionScreenshotCacheData getSessionScreenshotData(final String sessionUUID) {
        Result<Collection<ScreenshotDataRecord>> result = screenshotDataDAO.allOfSession(sessionUUID);
        
        if (result.hasError()) {
            log.warn("Failed to get all screenshot data for session: {}", sessionUUID);
            return null;
        } else {
            Collection<ScreenshotDataRecord> screenshotDataRecords = result.get();
            if (screenshotDataRecords == null) {
                log.warn("Failed to get screenshotDataRecords for session: {}", sessionUUID);
                return null;
            }
            if (log.isDebugEnabled()) {
                log.debug("Got SessionScreenshotCacheData for session: {} with {} entries", sessionUUID, screenshotDataRecords.size());
            }
            return new SessionScreenshotCacheData(sessionUUID, screenshotDataRecords);
        }
    }

    @CacheEvict(
            cacheNames = SESSION_SCREENSHOT_DATA_CACHE,
            key = "#sessionUUID")
    public void evictSessionScreenshotData(final String sessionUUID) {
        if (log.isTraceEnabled()) {
            log.trace("Eviction of session screenshot data from cache, sessionUUID: {}", sessionUUID);
        }
    }

    @Cacheable(
            cacheNames = SERVER_USER_CACHE,
            key = "#name",
            unless = "#result == null")
    public ServerUser serverUserByName(String name) {
        return userDAO.byUsername(name)
                .onError(error -> log.error("Failed to get ServerUser by name: {} cause: {}", name, error.getMessage()))
                .getOr(null);
    }

    @CacheEvict(
            cacheNames = SERVER_USER_CACHE,
            key = "#name")
    public void evictServerUserByName(String name) {
        if (log.isTraceEnabled()) {
            log.trace("Eviction of ServerUser from cache, name: {}", name);
        }
    }

    @Cacheable(
            cacheNames = PROCTORING_EXAM_CACHE,
            key = "#modelId",
            unless = "#result == null")
    public Exam getExamForProctoring(String modelId) {
        return examDAO
                .byModelId(modelId)
                .onError(error -> log.error("Failed to get Exam for proctoring modelId: {} cause: {}", modelId, error.getMessage()))
                .getOr(null);
    }

    @CacheEvict(
            cacheNames = PROCTORING_EXAM_CACHE,
            key = "#modelId")
    public void evictExamForProctoring(String modelId) {
        if (log.isTraceEnabled()) {
            log.trace("Eviction of Exam from cache, modelId: {}", modelId);
        }
    }

}
