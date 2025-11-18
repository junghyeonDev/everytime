package dev.junghyeon.everytime.entities.bbs;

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
public class CommentEntity implements IEntity<CommentEntity> {
    private int index;
    private int parentIndex;
    private int articleIndex;
    private int userIndex;
    private String content;
    private Date writtenAt;
    private boolean isAnonymous;
    private int anonymousOrder;
    private boolean isDeleted;

    @Override
    public void copyValuesOf(CommentEntity commentEntity) {
        this.index = commentEntity.index;
        this.parentIndex = commentEntity.parentIndex;
        this.articleIndex = commentEntity.articleIndex;
        this.userIndex = commentEntity.userIndex;
        this.content = commentEntity.content;
        this.writtenAt = commentEntity.writtenAt;
        this.isAnonymous = commentEntity.isAnonymous;
        this.anonymousOrder = commentEntity.anonymousOrder;
        this.isDeleted = commentEntity.isDeleted;
    }

    @Override
    public CommentEntity clone() {
        CommentEntity commentEntity = new CommentEntity();
        commentEntity.copyValuesOf(this);
        return commentEntity;
    }
}
