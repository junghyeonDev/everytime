package dev.junghyeon.everytime.services;

import dev.junghyeon.everytime.dtos.bbs.article.ReadCommentDto;
import dev.junghyeon.everytime.dtos.bbs.article.RealTimeArticleDto;
import dev.junghyeon.everytime.dtos.bbs.board.ListArticleDto;
import dev.junghyeon.everytime.entities.bbs.*;
import dev.junghyeon.everytime.entities.member.UserEntity;
import dev.junghyeon.everytime.enums.bbs.article.ArticleDeleteResult;
import dev.junghyeon.everytime.enums.bbs.article.ArticleReadResult;
import dev.junghyeon.everytime.enums.bbs.article.ArticleWriteResult;
import dev.junghyeon.everytime.enums.bbs.board.BoardListResult;
import dev.junghyeon.everytime.enums.bbs.board.HotArticleResult;
import dev.junghyeon.everytime.enums.bbs.board.StandardArticleLikeCount;
import dev.junghyeon.everytime.enums.member.user.MyCaseResult;
import dev.junghyeon.everytime.enums.bbs.comment.CommentDeleteResult;
import dev.junghyeon.everytime.enums.bbs.comment.CommentWriteResult;
import dev.junghyeon.everytime.enums.bbs.like.LikeResult;
import dev.junghyeon.everytime.enums.bbs.like.UnlikeResult;
import dev.junghyeon.everytime.enums.bbs.scrap.ScrapResult;
import dev.junghyeon.everytime.enums.bbs.scrap.UnscrapResult;
import dev.junghyeon.everytime.enums.member.user.Level;
import dev.junghyeon.everytime.enums.member.user.MyCase;
import dev.junghyeon.everytime.mappers.IBbsMapper;
import dev.junghyeon.everytime.mappers.IUserMapper;
import dev.junghyeon.everytime.utils.DateUtil;
import dev.junghyeon.everytime.vos.bbs.article.ArticleDeleteVo;
import dev.junghyeon.everytime.vos.bbs.article.ArticleReadVo;
import dev.junghyeon.everytime.vos.bbs.article.ArticleWriteVo;
import dev.junghyeon.everytime.vos.bbs.board.BoardListVo;
import dev.junghyeon.everytime.vos.bbs.board.HotArticleVo;
import dev.junghyeon.everytime.vos.member.user.MyCaseVo;
import dev.junghyeon.everytime.vos.bbs.comment.CommentDeleteVo;
import dev.junghyeon.everytime.vos.bbs.comment.CommentWriteVo;
import dev.junghyeon.everytime.vos.bbs.like.LikeVo;
import dev.junghyeon.everytime.vos.bbs.like.UnlikeVo;
import dev.junghyeon.everytime.vos.bbs.scrap.ScrapVo;
import dev.junghyeon.everytime.vos.bbs.scrap.UnscrapVo;
import org.apache.commons.lang3.tuple.ImmutablePair;
import org.apache.commons.lang3.tuple.Pair;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service(value = "dev.junghyeon.everytime.services.BbsService")
public class BbsService {
    public static final int ARTICLE_COUNT_PER_PAGE = 20;
    private final IBbsMapper bbsMapper;
    private final IUserMapper userMapper;

    public BbsService(IBbsMapper bbsMapper, IUserMapper userMapper) {
        this.bbsMapper = bbsMapper;
        this.userMapper = userMapper;
    }

    public static void main(String[] args) {
        ArrayList<Integer> a = new ArrayList<>();
        for(int i = 0 ;i<5;i++) {
            a.add(i);
        }
        System.out.println(a);
        a.add(2, -1);
        System.out.println(a);
    }

    private void checkDeletedComment(List<ReadCommentDto> comments) {
        int index = 0;
        while(index < comments.size() - 1) {
            ReadCommentDto currentComment = comments.get(index);
            ReadCommentDto nextComment = comments.get(index + 1);
            if(nextComment.getParentIndex() != 0 && currentComment.getIndex() != nextComment.getParentIndex()) {
                ReadCommentDto deletedComment = new ReadCommentDto();
                deletedComment.setDeleted(true);
                comments.add(index + 1, deletedComment);
                index++;
            }
            index++;
        }
    }

    public void deleteArticle(ArticleDeleteVo articleDeleteVo, UserEntity userEntity) {
        if (userEntity == null || userEntity.getIndex() == 0) {
            articleDeleteVo.setResult(ArticleDeleteResult.NOT_LOGIN);
            return;
        }
        ArticleEntity articleEntity = this.bbsMapper.selectArticleByIndexForDelete(articleDeleteVo.getIndex());
        if (articleEntity == null || articleEntity.getUserIndex() == 0) {
            articleDeleteVo.setResult(ArticleDeleteResult.NOT_FOUND);
            return;
        }
        if (articleEntity.getUserIndex() != userEntity.getIndex()) {
            articleDeleteVo.setResult(ArticleDeleteResult.NOT_ALLOWED);
            return;
        }
        articleDeleteVo.setResult(this.bbsMapper.deleteArticle(articleEntity) == 0
                ? ArticleDeleteResult.FAILURE
                : ArticleDeleteResult.SUCCESS);
    }

    public void deleteComment(CommentDeleteVo commentDeleteVo, UserEntity userEntity) {
        if (userEntity == null || userEntity.getIndex() == 0) {
            commentDeleteVo.setResult(CommentDeleteResult.NOT_LOGIN);
            return;
        }
        CommentEntity commentEntity = this.bbsMapper.selectCommentByIndex(commentDeleteVo.getIndex());
        if (commentEntity == null || commentEntity.getUserIndex() == 0) {
            commentDeleteVo.setResult(CommentDeleteResult.NOT_FOUND);
            return;
        }
        if (commentEntity.getUserIndex() != userEntity.getIndex()) {
            commentDeleteVo.setResult(CommentDeleteResult.NOT_ALLOWED);
            return;
        }
        commentEntity.setDeleted(true);
        commentDeleteVo.setResult(this.bbsMapper.updateComment(commentEntity) == 0
                ? CommentDeleteResult.FAILURE
                : CommentDeleteResult.SUCCESS);
    }

    public BoardEntity[] getBoardsByTypeIndex(int typeIndex, UserEntity userEntity) {
        return this.bbsMapper.selectBoardsByTypeIndex(typeIndex, userEntity.getCollege());
    }

    public ArticleEntity[] getHotArticles(UserEntity userEntity) {
        return this.bbsMapper.selectHotArticles(userEntity.getCollege(), StandardArticleLikeCount.HOT_ARTICLE_LIKE_COUNT);
    }

    public OptionEntity[] getOptions(BoardEntity boardEntity) {
        return this.bbsMapper.selectOptionsBySubBoardIndex(boardEntity.getSubBoardIndex());
    }

    public List<Pair<BoardEntity, List<ListArticleDto>>> getPreviews(UserEntity userEntity) {
        List<Pair<BoardEntity, List<ListArticleDto>>> previews = new ArrayList<>();
        BoardEntity[] boards = this.bbsMapper.selectBoardsForPreview(userEntity.getCollege());
        for (BoardEntity board : boards) {
            int count = board.isUntitled() ? 2 : 4;
            List<ListArticleDto> articles = this.bbsMapper.selectArticlesForBoardList(board.getIndex(), 0, count, 0);
            Pair<BoardEntity, List<ListArticleDto>> pair = new ImmutablePair<>(board, articles);
            previews.add(pair);
        }
        return previews;
    }

    public RealTimeArticleDto[] getRealTimeArticles(UserEntity userEntity) {
        return this.bbsMapper.selectRealTimeArticles(userEntity.getCollege());
    }

    public void like(LikeVo likeVo, UserEntity userEntity) {
        if (userEntity == null || userEntity.getIndex() == 0) {
            likeVo.setResult(LikeResult.NOT_LOGIN);
            return;
        }
        ArticleEntity articleEntity = this.bbsMapper.selectArticleByIndex(likeVo.getArticleIndex());
        if (articleEntity == null || articleEntity.getIndex() == 0) {
            likeVo.setResult(LikeResult.NOT_FOUND_ARTICLE);
            return;
        }
        if (likeVo.getCommentIndex() == 0) {
            // like to article
            if (likeVo.getCommentIndex() == 0 && userEntity.getIndex() == articleEntity.getUserIndex()) {
                likeVo.setResult(LikeResult.NOT_ALLOWED);
                return;
            }
        } else {
            // like to comment
            CommentEntity commentEntity = this.bbsMapper.selectCommentByIndex(likeVo.getCommentIndex());
            if (commentEntity == null || commentEntity.getIndex() == 0) {
                likeVo.setResult(LikeResult.NOT_FOUND_COMMENT);
                return;
            }
            if (likeVo.getCommentIndex() != 0 && userEntity.getIndex() == commentEntity.getUserIndex()) {
                likeVo.setResult(LikeResult.NOT_ALLOWED);
                return;
            }
        }
        LikeEntity likeEntityToCheck = new LikeEntity();
        likeEntityToCheck.setArticleIndex(articleEntity.getIndex());
        likeEntityToCheck.setCommentIndex(likeVo.getCommentIndex());
        likeEntityToCheck.setUserIndex(userEntity.getIndex());
        if (this.bbsMapper.selectLikeCount(likeEntityToCheck) != 0) {
            likeVo.setResult(LikeResult.ALREADY_LIKE);
            return;
        }
        likeVo.setArticleIndex(articleEntity.getIndex());
        likeVo.setUserIndex(userEntity.getIndex());
        likeVo.setCreatedAt(new Date());
        likeVo.setResult(this.bbsMapper.insertLike(likeVo) == 0
                ? LikeResult.FAILURE
                : LikeResult.SUCCESS);
    }

    public void listBoard(BoardListVo boardListVo, UserEntity userEntity, int optionIndex) {
        boardListVo.setArticleCountPerPage(BbsService.ARTICLE_COUNT_PER_PAGE);
        // set requestPage - minimum : 1
        if (boardListVo.getRequestPage() < 1) {
            boardListVo.setRequestPage(1);
        }
        BoardEntity boardEntity = this.bbsMapper.selectBoardByIdAndCollege(boardListVo.getId(), boardListVo.getCollege());
        // non-existing
        if (boardEntity == null || boardEntity.getIndex() == 0) {
            boardListVo.setResult(BoardListResult.NOT_FOUND);
            return;
        }
        boardListVo.copyValuesOf(boardEntity);
        int userLevel = Level.NON_MEMBER.level;
        if (userEntity != null) {
            userLevel = userEntity.getLevel();
        }
        // not allowed board to user
        if (userLevel > boardListVo.getListLevel()) {
            boardListVo.setResult(BoardListResult.NOT_ALLOWED);
            return;
        }
        // board exist and readable
        int articleCountPerPage = boardListVo.getArticleCountPerPage();
        int totalArticleCount = this.bbsMapper.selectArticleCountForBoardList(boardEntity.getIndex(), optionIndex);
        int minPage = 1;
        int maxPage = Math.max(minPage, totalArticleCount / articleCountPerPage + (totalArticleCount % articleCountPerPage == 0 ? 0 : 1));
        boardListVo.setMinPage(minPage);
        boardListVo.setMaxPage(maxPage);
        // set requestPage between minimum and maxPage
        if (boardListVo.getRequestPage() < minPage) {
            boardListVo.setRequestPage(minPage);
        }
        if (boardListVo.getRequestPage() > maxPage) {
            boardListVo.setRequestPage(maxPage);
        }
        List<ListArticleDto> articles = this.bbsMapper.selectArticlesForBoardList(
                boardListVo.getIndex(), // boardIndex
                optionIndex,
                boardListVo.getArticleCountPerPage(), // count
                (boardListVo.getRequestPage() - 1) * boardListVo.getArticleCountPerPage() // offset,
        );
        boardListVo.setArticles(articles);
        boardListVo.setResult(BoardListResult.SUCCESS);
    }

    public void listBoard(MyCaseVo myCaseVo, UserEntity userEntity, MyCase myCase) {
        myCaseVo.setArticleCountPerPage(BbsService.ARTICLE_COUNT_PER_PAGE);
        // set requestPage - minimum : 1
        if (myCaseVo.getRequestPage() < 1) {
            myCaseVo.setRequestPage(1);
        }
        // board exist and readable
        int articleCountPerPage = myCaseVo.getArticleCountPerPage();
        int totalArticleCount = 0;
        switch (myCase) {
            case MY_ARTICLE:
                totalArticleCount = this.bbsMapper.selectArticleCountForMyArticle(userEntity);
                break;
            case MY_COMMENT_ARTICLE:
                totalArticleCount = this.bbsMapper.selectArticleCountForMyCommentArticle(userEntity);
                break;
            case MY_SCRAP:
                totalArticleCount = this.bbsMapper.selectArticleCountForMyScrap(userEntity);
        }
        int minPage = 1;
        int maxPage = Math.max(minPage, totalArticleCount / articleCountPerPage + (totalArticleCount % articleCountPerPage == 0 ? 0 : 1));
        myCaseVo.setMinPage(minPage);
        myCaseVo.setMaxPage(maxPage);
        // set requestPage between minimum and maxPage
        if (myCaseVo.getRequestPage() < minPage) {
            myCaseVo.setRequestPage(minPage);
        }
        if (myCaseVo.getRequestPage() > maxPage) {
            myCaseVo.setRequestPage(maxPage);
        }
        List<ListArticleDto> articles = null;
        switch (myCase) {
            case MY_ARTICLE:
                articles = this.bbsMapper.selectArticlesForMyArticle(
                        userEntity.getIndex(),
                        myCaseVo.getArticleCountPerPage(), // count
                        (myCaseVo.getRequestPage() - 1) * myCaseVo.getArticleCountPerPage() // offset
                );
                break;
            case MY_COMMENT_ARTICLE:
                articles = this.bbsMapper.selectArticlesForMyCommentArticle(
                        userEntity.getIndex(),
                        myCaseVo.getArticleCountPerPage(), // count
                        (myCaseVo.getRequestPage() - 1) * myCaseVo.getArticleCountPerPage() // offset
                );
                break;
            case MY_SCRAP:
                articles = this.bbsMapper.selectArticlesForMyScrap(
                        userEntity.getIndex(),
                        myCaseVo.getArticleCountPerPage(), // count
                        (myCaseVo.getRequestPage() - 1) * myCaseVo.getArticleCountPerPage() // offset
                );
        }
        myCaseVo.setArticles(articles);
        myCaseVo.setResult(articles == null
                ? MyCaseResult.FAILURE
                : MyCaseResult.SUCCESS);
    }

    public void listBoard(HotArticleVo hotArticleVo, UserEntity userEntity, int likeCount) {
        hotArticleVo.setArticleCountPerPage(BbsService.ARTICLE_COUNT_PER_PAGE);
        // set requestPage - minimum : 1
        if (hotArticleVo.getRequestPage() < 1) {
            hotArticleVo.setRequestPage(1);
        }
        List<ListArticleDto> articles = this.bbsMapper.selectArticlesByLikeCount(
                userEntity.getCollege(),
                hotArticleVo.getArticleCountPerPage(), // count
                (hotArticleVo.getRequestPage() - 1) * hotArticleVo.getArticleCountPerPage(),
                likeCount
        ); // offset
        if (articles == null) {
            hotArticleVo.setResult(HotArticleResult.FAILURE);
            return;
        }
        hotArticleVo.setArticles(articles);
        int articleCountPerPage = hotArticleVo.getArticleCountPerPage();
        int totalArticleCount = articles.size();
        int minPage = 1;
        int maxPage = Math.max(minPage, totalArticleCount / articleCountPerPage + (totalArticleCount % articleCountPerPage == 0 ? 0 : 1));
        hotArticleVo.setMinPage(minPage);
        hotArticleVo.setMaxPage(maxPage);
        // set requestPage between minimum and maxPage
        if (hotArticleVo.getRequestPage() < minPage) {
            hotArticleVo.setRequestPage(minPage);
        }
        if (hotArticleVo.getRequestPage() > maxPage) {
            hotArticleVo.setRequestPage(maxPage);
        }
        hotArticleVo.setResult(HotArticleResult.SUCCESS);
    }

    public void readArticle(ArticleReadVo articleReadVo, UserEntity userEntity) {
        ArticleEntity articleEntity = this.bbsMapper.selectArticleByIndex(articleReadVo.getIndex());
        if (articleEntity == null || articleEntity.getIndex() == 0) {
            articleReadVo.setResult(ArticleReadResult.NOT_FOUND);
            return;
        }
        BoardEntity boardEntity = this.bbsMapper.selectBoardByIndex(articleEntity.getBoardIndex());
        int userLevel = Level.NON_MEMBER.level;
        if (userEntity != null) {
            userLevel = userEntity.getLevel();
        }
        if (userLevel > boardEntity.getReadLevel()) {
            articleReadVo.setResult(ArticleReadResult.NOT_ALLOWED);
            return;
        }
        articleReadVo.copyValuesOf(articleEntity);
        UserEntity writerEntity = this.userMapper.selectUserByIndex(articleEntity.getUserIndex());
        articleReadVo.setBoardId(boardEntity.getId());
        articleReadVo.setBoardName(boardEntity.getName());
        articleReadVo.setUserNickname(writerEntity.getNickname());
        articleReadVo.setLikeCount(this.bbsMapper.selectLikeCountForArticleRead(articleEntity.getIndex()));
        articleReadVo.setCommentCount(this.bbsMapper.selectCommentCountForArticleRead(articleEntity.getIndex()));
        articleReadVo.setScrapCount(this.bbsMapper.selectScrapCountForArticleRead(articleEntity.getIndex()));
        articleReadVo.setComments(this.bbsMapper.selectCommentsForArticleRead(articleReadVo.getIndex()));
        this.checkDeletedComment(articleReadVo.getComments());
        articleReadVo.setResult(ArticleReadResult.SUCCESS);
    }

    public void scrap(ScrapVo scrapVo, UserEntity userEntity) {
        if (userEntity == null || userEntity.getIndex() == 0) {
            scrapVo.setResult(ScrapResult.NOT_LOGIN);
            return;
        }
        ArticleEntity articleEntity = this.bbsMapper.selectArticleByIndex(scrapVo.getArticleIndex());
        if (articleEntity == null || articleEntity.getIndex() == 0) {
            scrapVo.setResult(ScrapResult.NOT_FOUND);
            return;
        }
//        if (userEntity.getIndex() == articleEntity.getUserIndex()) {
//            scrapVo.setResult(ScrapResult.NOT_ALLOWED);
//            return;
//        }
        ScrapEntity scrapEntity = new ScrapEntity();
        scrapEntity.setArticleIndex(articleEntity.getIndex());
        scrapEntity.setUserIndex(userEntity.getIndex());
        if (this.bbsMapper.selectScrapCount(scrapEntity) != 0) {
            scrapVo.setResult(ScrapResult.ALREADY_SCRAP);
            return;
        }
        scrapVo.setArticleIndex(articleEntity.getIndex());
        scrapVo.setUserIndex(userEntity.getIndex());
        scrapVo.setCreatedAt(new Date());
        scrapVo.setResult(this.bbsMapper.insertScrap(scrapVo) == 0
                ? ScrapResult.FAILURE
                : ScrapResult.SUCCESS);
    }

    public void unlike(UnlikeVo unlikeVo, UserEntity userEntity) {
        if (userEntity == null || userEntity.getIndex() == 0) {
            unlikeVo.setResult(UnlikeResult.NOT_LOGIN);
            return;
        }
        if (this.bbsMapper.selectLikeCount(unlikeVo) == 0) {
            unlikeVo.setResult(UnlikeResult.NOT_FOUND);
            return;
        }
        unlikeVo.setResult(this.bbsMapper.deleteLike(unlikeVo) == 0
                ? UnlikeResult.FAILURE
                : UnlikeResult.SUCCESS);
    }

    public void unscrap(UnscrapVo unscrapVo, UserEntity userEntity) {
        if (userEntity == null || userEntity.getIndex() == 0) {
            unscrapVo.setResult(UnscrapResult.NOT_LOGIN);
            return;
        }
        unscrapVo.setUserIndex(userEntity.getIndex());
        if (this.bbsMapper.selectScrapCount(unscrapVo) == 0) {
            unscrapVo.setResult(UnscrapResult.NOT_FOUND);
            return;
        }
        unscrapVo.setResult(this.bbsMapper.deleteScrap(unscrapVo) == 0
                ? UnscrapResult.FAILURE
                : UnscrapResult.SUCCESS);
    }

    public void writeArticle(ArticleWriteVo articleWriteVo, UserEntity userEntity) {
        if (userEntity == null || userEntity.getIndex() == 0) {
            articleWriteVo.setResult(ArticleWriteResult.NOT_LOGIN);
            return;
        }
        if (articleWriteVo.getContent() == null || articleWriteVo.getContent().equals("")) {
            System.out.println("case1");
            articleWriteVo.setResult(ArticleWriteResult.ILLEGAL);
            return;
        }
        BoardEntity boardEntity = this.bbsMapper.selectBoardByIndex(articleWriteVo.getBoardIndex());
        if (boardEntity == null || boardEntity.getId() == null) {
            articleWriteVo.setResult(ArticleWriteResult.NOT_FOUND);
            return;
        }
        if (!boardEntity.isUntitled() && articleWriteVo.getTitle() == null) {
            System.out.println("case2");
            articleWriteVo.setResult(ArticleWriteResult.ILLEGAL);
            return;
        }
        OptionEntity[] optionEntities = getOptions(boardEntity);
        boolean isOptionIndexValid = false;
        for (OptionEntity optionEntity : optionEntities) {
            if (optionEntity.getIndex() == articleWriteVo.getOptionIndex()) {
                isOptionIndexValid = true;
                break;
            }
        }
        if (!isOptionIndexValid) {
            System.out.println("case3");
            articleWriteVo.setResult(ArticleWriteResult.ILLEGAL);
            return;
        }
        if (boardEntity.getWriteLevel() < userEntity.getLevel()) {
            articleWriteVo.setResult(ArticleWriteResult.NOT_ALLOWED);
            return;
        }
        articleWriteVo.setUserIndex(userEntity.getIndex());
        articleWriteVo.setWrittenAt(new Date());
        articleWriteVo.setResult(this.bbsMapper.insertArticle(articleWriteVo) == 0
                ? ArticleWriteResult.FAILURE
                : ArticleWriteResult.SUCCESS);
    }

    public void writeComment(CommentWriteVo commentWriteVo, UserEntity userEntity) {
        if (userEntity == null || userEntity.getIndex() == 0) {
            commentWriteVo.setResult(CommentWriteResult.NOT_LOGIN);
            return;
        }
        if (commentWriteVo.getContent() == null || commentWriteVo.getContent().equals("")) {
            commentWriteVo.setResult(CommentWriteResult.ILLEGAL);
            return;
        }
        ArticleEntity articleEntity = this.bbsMapper.selectArticleByIndex(commentWriteVo.getArticleIndex());
        if (articleEntity == null || articleEntity.getIndex() == 0) {
            commentWriteVo.setResult(CommentWriteResult.NOT_FOUND);
            return;
        }
        BoardEntity boardEntity = this.bbsMapper.selectBoardByIndex(articleEntity.getBoardIndex());
        if (boardEntity.getWriteLevel() < userEntity.getLevel()) {
            commentWriteVo.setResult(CommentWriteResult.NOT_ALLOWED);
            return;
        }
        commentWriteVo.setUserIndex(userEntity.getIndex());
        commentWriteVo.setWrittenAt(new Date());
        commentWriteVo.setAnonymous(commentWriteVo.getStringAnonymous().equals("true"));
        commentWriteVo.setUserNickname(userEntity.getNickname());
        commentWriteVo.setDeleted(false);
        commentWriteVo.setFormattedWrittenAt(DateUtil.format(commentWriteVo.getWrittenAt()));
        int anonymousOrder = articleEntity.getUserIndex() == commentWriteVo.getUserIndex()
                ? 0
                : this.bbsMapper.selectAnonymousOrder(commentWriteVo.getArticleIndex(), commentWriteVo.getUserIndex());
        if (anonymousOrder == -1) {
            commentWriteVo.setAnonymousOrder(this.bbsMapper.selectNewAnonymousOrder(commentWriteVo.getArticleIndex()));
        } else {
            commentWriteVo.setAnonymousOrder(anonymousOrder);
        }
        commentWriteVo.setResult(this.bbsMapper.insertComment(commentWriteVo) == 0
                ? CommentWriteResult.FAILURE
                : CommentWriteResult.SUCCESS);
    }


}
