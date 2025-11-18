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
public class ArticleEntity implements IEntity<ArticleEntity> {
    private int index;
    private int boardIndex;
    private int optionIndex;
    private int userIndex;
    private String title;
    private String content;
    private Date writtenAt;
    private boolean isQuestion;
    private boolean isAnonymous;
    
    @Override
    public void copyValuesOf(ArticleEntity articleEntity) {
        this.index = articleEntity.index;
        this.boardIndex = articleEntity.boardIndex;
        this.optionIndex = articleEntity.optionIndex;
        this.userIndex = articleEntity.userIndex;
        this.title = articleEntity.title;
        this.content = articleEntity.content;
        this.writtenAt = articleEntity.writtenAt;
        this.isQuestion = articleEntity.isQuestion;
        this.isAnonymous = articleEntity.isAnonymous;
    }

    @Override
    public ArticleEntity clone() {
        ArticleEntity articleEntity = new ArticleEntity();
        articleEntity.copyValuesOf(this);
        return articleEntity;
    }
}
