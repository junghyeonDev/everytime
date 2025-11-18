package dev.junghyeon.everytime.entities.bbs;

import dev.junghyeon.everytime.interfaces.IEntity;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BoardEntity implements IEntity<BoardEntity> {
    private int index;
    private String id;
    private String name;
    private String college;
    private int typeIndex;
    private int subBoardIndex;
    private int listLevel;
    private int readLevel;
    private int writeLevel;
    private int commentLevel;
    private boolean isUntitled;

    @Override
    public void copyValuesOf(BoardEntity boardEntity) {
        this.index = boardEntity.index;
        this.id = boardEntity.id;
        this.name = boardEntity.name;
        this.college = boardEntity.college;
        this.typeIndex = boardEntity.typeIndex;
        this.subBoardIndex = boardEntity.subBoardIndex;
        this.listLevel = boardEntity.listLevel;
        this.readLevel = boardEntity.readLevel;
        this.writeLevel = boardEntity.writeLevel;
        this.commentLevel = boardEntity.commentLevel;
        this.isUntitled = boardEntity.isUntitled;
    }

    @Override
    public BoardEntity clone() {
        BoardEntity boardEntity = new BoardEntity();
        boardEntity.copyValuesOf(this);
        return boardEntity;
    }
}
