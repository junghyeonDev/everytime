package dev.junghyeon.everytime.entities.system;

import lombok.Getter;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
public class ExceptionLogEntity {
    private long index;
    private Date createdAt;
    private String message;
    private String stacktrace;
}
