package dev.junghyeon.everytime.vos.bbs.board;

import dev.junghyeon.everytime.dtos.bbs.board.ListArticleDto;
import dev.junghyeon.everytime.entities.bbs.BoardEntity;
import dev.junghyeon.everytime.enums.bbs.board.BoardListResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class BoardListVo extends BoardEntity implements IResult<BoardListResult> {
    private BoardListResult result;
    private int articleCountPerPage;
    private int requestPage;
    private int minPage;
    private int maxPage;
    private List<ListArticleDto> articles;
}
