package dev.junghyeon.everytime.entities.system;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class ActivityLogEntity {
    private long index;
    private Date createdAt;
    private String clientIp;
    private String clientUa;
    private String requestUri;
    private String result;
}
