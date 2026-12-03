/*
 * Copyright (c) 2024 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.server.datalayer.dao;

import java.util.Collection;
import java.util.List;
import java.util.Set;

import ch.ethz.seb.sps.domain.model.EntityKey;
import ch.ethz.seb.sps.domain.model.FilterMap;
import ch.ethz.seb.sps.domain.model.service.Group;
import ch.ethz.seb.sps.domain.model.service.GroupViewData;
import ch.ethz.seb.sps.utils.Result;

public interface GroupDAO extends ActivatableEntityDAO<Group, Group> {

    boolean existsByUUID(String groupUUID);

    Result<Collection<Group>> byExamUUID(String examUUD);

    Result<Group> createNew(String name);

    Result<Collection<Group>> byGroupName(FilterMap filterMap);

    Result<Collection<Group>> byExamId(Long examId);

    Result<GroupViewData> getGroupWithExamData(Long groupId);

    Result<Collection<Long>> getGroupIdsWithExamData(
            FilterMap filterMap,
            Collection<Long> prePredicated);

    Result<Collection<GroupViewData>> getGroupsWithExamData(
            FilterMap filterMap,
            Collection<Long> prePredicated);

    Result<Collection<EntityKey>> applyActivationForAllOfExam(Long examId, boolean activation);

    Result<Collection<Long>> allIdsForExamsIds(Collection<Long> examPKs);

    Result<Collection<String>> markGroupsForUpdate(Long examId);

    boolean needsUpdate(String groupUUID, Long lastUpdateTime);

    Result<Collection<String>> activeGroupUUIDs();

    Result<Collection<Long>> getGroupIdsForExam(Long examId);

    @Override
    default Result<Collection<EntityKey>> delete(Set<EntityKey> all) {
        return Result.ofRuntimeError("Direct mass deletion is unsupported for Groups!");
    }

    /** This only deletes the group and its dependencies but not the related sessions.
     *  Make sure the sessions has been deleted before calling this. Otherwise, it will throw
     *  an SQL exception due to constraint validation
     * @param groupUUID The uuid of the group to delete */
    void scheduledDelete(String groupUUID);
}
