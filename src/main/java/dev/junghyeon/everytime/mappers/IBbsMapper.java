package dev.junghyeon.everytime.mappers;

import dev.junghyeon.everytime.dtos.bbs.article.ReadCommentDto;
import dev.junghyeon.everytime.dtos.bbs.article.RealTimeArticleDto;
import dev.junghyeon.everytime.dtos.bbs.board.ListArticleDto;
import dev.junghyeon.everytime.entities.bbs.*;
import dev.junghyeon.everytime.entities.member.UserEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface IBbsMapper {
    int deleteArticle(ArticleEntity articleEntity);

    int deleteLike(LikeEntity likeEntity);

    int deleteScrap(ScrapEntity scrapEntity);

    int insertArticle(ArticleEntity articleEntity);

    int insertComment(CommentEntity commentEntity);

    int insertLike(LikeEntity likeEntity);

    int insertScrap(ScrapEntity scrapEntity);

    int selectAnonymousOrder(@Param(value = "articleIndex") int articleIndex,
                             @Param(value = "userIndex") int userIndex);

    ArticleEntity selectArticleByIndex(@Param(value = "index") int index);

    ArticleEntity selectArticleByIndexForDelete(@Param(value = "index") int index);

    int selectArticleCountForBoardList(@Param(value = "boardIndex") int boardIndex,
                                                    @Param(value = "optionIndex") int optionIndex);

    int selectArticleCountForMyArticle(UserEntity userEntity);

    int selectArticleCountForMyCommentArticle(UserEntity userEntity);

    int selectArticleCountForMyScrap(UserEntity userEntity);

    List<ListArticleDto> selectArticlesForBoardList(@Param(value = "boardIndex") int boardIndex,
                                                    @Param(value = "optionIndex") int optionIndex,
                                                    @Param(value = "count") int count,
                                                    @Param(value = "offset") int offset);

    List<ListArticleDto> selectArticlesByLikeCount(@Param(value = "college") String college,
                                                   @Param(value = "count") int count,
                                                   @Param(value = "offset") int offset,
                                                   @Param(value = "likeCount") int likeCount);

    List<ListArticleDto> selectArticlesForMyArticle(@Param(value = "userIndex") int userIndex,
                                                    @Param(value = "count") int count,
                                                    @Param(value = "offset") int offset);

    List<ListArticleDto> selectArticlesForMyCommentArticle(@Param(value = "userIndex") int userIndex,
                                                           @Param(value = "count") int count,
                                                           @Param(value = "offset") int offset);

    List<ListArticleDto> selectArticlesForMyScrap(@Param(value = "userIndex") int userIndex,
                                                  @Param(value = "count") int count,
                                                  @Param(value = "offset") int offset);


    BoardEntity selectBoardByIdAndCollege(@Param(value = "id") String id,
                                          @Param(value = "college") String college);

    BoardEntity selectBoardByIndex(@Param(value = "index") int index);

    BoardEntity[] selectBoardsByTypeIndex(@Param(value = "typeIndex") int typeIndex,
                                          @Param(value = "college") String college);

    BoardEntity[] selectBoardsForPreview(@Param(value = "college") String college);

    CommentEntity selectCommentByIndex(@Param(value = "index") int index);

    int selectCommentCountForArticleRead(@Param(value = "articleIndex") int articleIndex);

    List<ReadCommentDto> selectCommentsForArticleRead(@Param(value = "articleIndex") int articleIndex);

    ArticleEntity[] selectHotArticles(@Param(value = "college") String college,
                                      @Param(value = "likeCount") int likeCount);

    int selectLikeCount(LikeEntity likeEntity);

    int selectLikeCountForArticleRead(@Param(value = "articleIndex") int articleIndex);

    int selectNewAnonymousOrder(@Param(value = "articleIndex") int articleIndex);

    OptionEntity[] selectOptionsBySubBoardIndex(@Param(value = "subBoardIndex") int index);

    RealTimeArticleDto[] selectRealTimeArticles(@Param(value = "college") String college);

    int selectScrapCount(ScrapEntity scrapEntity);

    int selectScrapCountForArticleRead(@Param(value = "articleIndex") int articleIndex);

    int updateComment(CommentEntity commentEntity);

}
