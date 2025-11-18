package dev.junghyeon.everytime.entities.bbs;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class OptionEntity {
    private int index;
    private int subBoardIndex;
    private String text;
}
