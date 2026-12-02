package dev.joaomario.enrollment.service;

import dev.joaomario.enrollment.dto.status.StatusResponse;
import org.bson.Document;
import org.springframework.data.mongodb.MongoDatabaseFactory;
import org.springframework.stereotype.Service;

@Service
public class StatusService {

    private static final String ONLINE = "online";
    private static final String OFFLINE = "offline";

    private final MongoDatabaseFactory mongoDatabaseFactory;

    public StatusService(MongoDatabaseFactory mongoDatabaseFactory) {
        this.mongoDatabaseFactory = mongoDatabaseFactory;
    }

    public StatusResponse getStatus() {
        return new StatusResponse(ONLINE, isMongoDbOnline() ? ONLINE : OFFLINE);
    }

    private boolean isMongoDbOnline() {
        try {
            mongoDatabaseFactory.getMongoDatabase().runCommand(new Document("ping", 1));
            return true;
        } catch (RuntimeException exception) {
            return false;
        }
    }
}
