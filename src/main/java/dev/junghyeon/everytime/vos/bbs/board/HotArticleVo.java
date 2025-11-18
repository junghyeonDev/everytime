package dev.junghyeon.everytime.vos.bbs.board;

import dev.junghyeon.everytime.dtos.bbs.board.ListArticleDto;
import dev.junghyeon.everytime.enums.bbs.board.HotArticleResult;
import dev.junghyeon.everytime.enums.member.user.MyCaseResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class HotArticleVo implements IResult<HotArticleResult> {
    private HotArticleResult result;
    private int articleCountPerPage;
    private int requestPage;
    private int minPage;
    private int maxPage;
    private List<ListArticleDto> articles;
}
