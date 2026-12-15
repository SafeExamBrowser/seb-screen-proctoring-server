/*
 * Copyright (c) 2024 ETH Zürich, IT Services
 *
 * This Source Code Form is subject to the terms of the Mozilla Public
 * License, v. 2.0. If a copy of the MPL was not distributed with this
 * file, You can obtain one at http://mozilla.org/MPL/2.0/.
 */

package ch.ethz.seb.sps.server.datalayer.dao;

import ch.ethz.seb.sps.domain.model.user.ServerUser;
import ch.ethz.seb.sps.domain.model.user.UserInfo;
import ch.ethz.seb.sps.domain.model.user.UserMod;
import ch.ethz.seb.sps.utils.Result;

public interface UserDAO extends ActivatableEntityDAO<UserInfo, UserMod> {

    Result<Long> getUserIdByUUID(String userUUID);

    /** Get active user by name.
     * This only gets active users. If there is a user with the name but not active this will return
     * a Result with NoResourceFound
     * @param username the users name to search for active users
     * @return Result refer to the found user or to an error when happened */
    Result<ServerUser> byUsername(String username);

    /** Get user by name if one exists whether it is active or not.
     * @param username the users name to search for active users
     * @return Result refer to the found user or to an error when happened */
    Result<ServerUser> existsUserByUsername(String username);

    Result<UserInfo> changePassword(String modelId, CharSequence newPassword);

    /** This can be used to synchronize a user account data with given userData.
     * If the user account with given name exists already on this service, the
     * given attributes are saved for the user.
     * If there is no user account yet on the system, it creates a new one with
     * the given attributes.
     *
     * @param userData the user account data to synchronize
     * @return Result refer to the new user account data or to an error when happened */
    Result<UserInfo> synchronizeUserAccount(UserMod userData);

}
