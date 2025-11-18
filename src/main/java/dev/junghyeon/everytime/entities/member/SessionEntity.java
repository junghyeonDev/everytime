package dev.junghyeon.everytime.entities.member;

import dev.junghyeon.everytime.interfaces.IEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SessionEntity implements IEntity<SessionEntity> {
    public static final String ATTRIBUTE_NAME = "sessionEntity";
    private Date createdAt;
    private Date updatedAt;
    private Date expiresAt;
    private boolean isExpired;
    private int userIndex;
    private String key;
    private String ua;

    @Override
    public void copyValuesOf(SessionEntity sessionEntity) {
        this.createdAt = sessionEntity.createdAt;
        this.updatedAt = sessionEntity.updatedAt;
        this.expiresAt = sessionEntity.expiresAt;
        this.isExpired = sessionEntity.isExpired;
        this.userIndex = sessionEntity.userIndex;
        this.key = sessionEntity.key;
        this.ua = sessionEntity.ua;
    }

    @Override
    public SessionEntity clone() {
        SessionEntity sessionEntity = new SessionEntity();
        sessionEntity.copyValuesOf(this);
        return sessionEntity;
    }
}
