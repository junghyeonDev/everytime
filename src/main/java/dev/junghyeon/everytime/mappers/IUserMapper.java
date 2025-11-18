package dev.junghyeon.everytime.mappers;

import dev.junghyeon.everytime.dtos.user.ListCollegeDto;
import dev.junghyeon.everytime.entities.member.SessionEntity;
import dev.junghyeon.everytime.entities.member.UserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IUserMapper {
    int insertSession(SessionEntity sessionEntity);

    int insertUser(UserEntity userEntity);

    int selectCountByEmail(@Param(value = "email") String email);

    int selectCountById(@Param(value = "id") String id);

    int selectCountByNickname(@Param(value = "nickname") String nickname);

    UserEntity selectUser(UserEntity userEntity);

    SessionEntity selectSessionByKeyAndUa(@Param(value = "key") String key,
                                          @Param(value = "ua") String ua);

    UserEntity selectUserByIndex(@Param(value = "index") int index);

    String[] selectUserColleges();

    ListCollegeDto[] selectUserCollegesForList();

    int[] selectUserStudentClasses();

    int updateSession(SessionEntity sessionEntity);
}
