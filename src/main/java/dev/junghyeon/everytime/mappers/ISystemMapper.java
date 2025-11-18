package dev.junghyeon.everytime.mappers;

import dev.junghyeon.everytime.entities.system.ActivityLogEntity;
import dev.junghyeon.everytime.entities.system.BannedIpEntity;
import dev.junghyeon.everytime.entities.system.ExceptionLogEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface ISystemMapper {
    int insertActivityLog(ActivityLogEntity activityLogEntity);

    int insertBannedIp(BannedIpEntity bannedIpEntity);

    int insertExceptionLog(ExceptionLogEntity exceptionLogEntity);

    int selectBadActivityCountByIp(
            @Param(value = "ip") String ip,
            @Param(value = "lookBackSeconds") int lookBackSeconds);

    int selectBannedIpCountByIp(
            @Param(value = "ip") String ip);

    int selectBannedIpCountByIpAll(
            @Param(value = "ip") String ip);

}
