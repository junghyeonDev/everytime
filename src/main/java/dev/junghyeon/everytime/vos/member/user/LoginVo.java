package dev.junghyeon.everytime.vos.member.user;

import dev.junghyeon.everytime.entities.member.SessionEntity;
import dev.junghyeon.everytime.entities.member.UserEntity;
import dev.junghyeon.everytime.enums.member.user.LoginResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LoginVo extends UserEntity implements IResult<LoginResult> {
    private LoginResult result;
    private boolean isAutologin;
    private SessionEntity sessionEntity;
}
