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
public class ScrapEntity {
    private int index;
    private int articleIndex;
    private int userIndex;
    private Date createdAt;
}
