package model;

import java.time.LocalDateTime;

public interface Publishable {

    void schedule(LocalDateTime dateTime);

    void publish();
    
    boolean canPublish(LocalDateTime currentTime);

    LocalDateTime getScheduledDate();
}



