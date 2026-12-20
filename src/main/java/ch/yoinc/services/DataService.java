package ch.yoinc.services;

import ch.yoinc.models.InternalUser;

import java.util.List;

public class DataService extends BaseService {

    public DataService() {
    }

    /**
     * Returns all Destiny users.
     *
     * @param botID the Discord application ID of this bot
     * @return List of InternalUser objects
     */
    public List<InternalUser> getAllDestinyUsers(String botID) {
        return connection.getAllDestinyUsers(botID);
    }
}
