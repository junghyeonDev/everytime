package dev.junghyeon.everytime.vos.member.user;

import dev.junghyeon.everytime.entities.member.UserEntity;
import dev.junghyeon.everytime.enums.member.user.RegisterResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class RegisterVo extends UserEntity implements IResult<RegisterResult> {
    RegisterResult result;
}
