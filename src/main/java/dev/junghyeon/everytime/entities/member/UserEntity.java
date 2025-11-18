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
public class UserEntity implements IEntity<UserEntity> {
    public static final String ATTRIBUTE_NAME = "userEntity";
    private int index;
    private String id;
    private String email;
    private String password;
    private String nickname;
    private String college;
    private int studentClass;
    private int level;
    private Date registeredAt;
    private Date modifiedAt;
    private boolean isDeleted;
    private boolean isSuspended;

    @Override
    public void copyValuesOf(UserEntity userEntity) {
        this.index = userEntity.index;
        this.id = userEntity.id;
        this.email = userEntity.email;
        this.password = userEntity.password;
        this.nickname = userEntity.nickname;
        this.college = userEntity.college;
        this.studentClass = userEntity.studentClass;
        this.level = userEntity.level;
        this.registeredAt = userEntity.registeredAt;
        this.modifiedAt = userEntity.modifiedAt;
        this.isDeleted = userEntity.isDeleted;
        this.isSuspended = userEntity.isSuspended;
    }

    @Override
    public UserEntity clone() {
        UserEntity userEntity = new UserEntity();
        userEntity.copyValuesOf(this);
        return userEntity;
    }

}
