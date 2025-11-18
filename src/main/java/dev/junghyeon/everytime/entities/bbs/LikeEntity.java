package dev.junghyeon.everytime.entities.bbs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Date;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class LikeEntity {
    private int index;
    private int articleIndex;
    private int commentIndex;
    private int userIndex;
    private Date createdAt;
}
