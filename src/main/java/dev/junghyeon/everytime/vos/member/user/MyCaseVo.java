package dev.junghyeon.everytime.vos.member.user;

import dev.junghyeon.everytime.dtos.bbs.board.ListArticleDto;
import dev.junghyeon.everytime.enums.member.user.MyCaseResult;
import dev.junghyeon.everytime.interfaces.IResult;
import lombok.Getter;
import lombok.Setter;

import java.util.List;

@Getter
@Setter
public class MyCaseVo implements IResult<MyCaseResult> {
    private MyCaseResult result;
    private int articleCountPerPage;
    private int requestPage;
    private int minPage;
    private int maxPage;
    private List<ListArticleDto> articles;
}
