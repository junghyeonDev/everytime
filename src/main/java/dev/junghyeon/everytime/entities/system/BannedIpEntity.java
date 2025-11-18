package dev.junghyeon.everytime.entities.system;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class BannedIpEntity {
    private long index;
    private Date createdAt;
    private Date expiresAt;
    private boolean isExpired;
    private String ip;
}
