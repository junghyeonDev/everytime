package dev.junghyeon.everytime.controllers;

import dev.junghyeon.everytime.dtos.bbs.article.ReadCommentDto;
import dev.junghyeon.everytime.entities.member.UserEntity;
import dev.junghyeon.everytime.enums.bbs.article.ArticleWriteResult;
import dev.junghyeon.everytime.enums.bbs.board.StandardArticleLikeCount;
import dev.junghyeon.everytime.enums.bbs.comment.CommentWriteResult;
import dev.junghyeon.everytime.services.BbsService;
import dev.junghyeon.everytime.services.SystemService;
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
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.thymeleaf.context.IContext;

import javax.servlet.http.HttpServletRequest;

@Controller(value = "dev.junghyeon.everytime.controllers.BbsController")
@RequestMapping(value = "/bbs")
public class BbsController extends StandardController {
    private final BbsService bbsService;
    private final TemplateEngine templateEngine; // generate html from vo

    public BbsController(SystemService systemService, BbsService bbsService, TemplateEngine templateEngine) {
        super(systemService);
        this.bbsService = bbsService;
        this.templateEngine = templateEngine;
    }

    @RequestMapping(value = "article/delete", method = RequestMethod.POST)
    @ResponseBody
    public ArticleDeleteVo postArticleDelete(
            HttpServletRequest request,
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            ArticleDeleteVo articleDeleteVo
    ) {
        articleDeleteVo.setResult(null);
        this.bbsService.deleteArticle(articleDeleteVo, userEntity);
        this.systemService.putActivityLog(request, articleDeleteVo);
        return articleDeleteVo;
    }

    @RequestMapping(value = "article/read/{articleId}", method = RequestMethod.GET)
    public ModelAndView getArticleRead(
            HttpServletRequest request,
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            @PathVariable(value = "articleId", required = true) int articleId,
            ArticleReadVo articleReadVo,
            ModelAndView modelAndView
    ) {
        if (userEntity == null) {
            modelAndView.setViewName("redirect:/user/login?prev=/bbs/article/read/" + articleId);
            return modelAndView;
        }
        articleReadVo.setIndex(articleId);
        articleReadVo.setResult(null);
        this.bbsService.readArticle(articleReadVo, userEntity);
        modelAndView.addObject("p", request.getParameter("p"));
        modelAndView.addObject("articleReadVo", articleReadVo);
        this.addObjectsToAside(modelAndView, this.bbsService, userEntity);
        this.addObjectsToHeader(modelAndView, this.bbsService, userEntity);
        modelAndView.setViewName("bbs/read");
        return modelAndView;
    }

    @RequestMapping(value = "article/write", method = RequestMethod.POST)
    public ModelAndView postArticleWrite(
            HttpServletRequest request,
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            ArticleWriteVo articleWriteVo,
            ModelAndView modelAndView
    ) {
        articleWriteVo.setResult(null);
        this.bbsService.writeArticle(articleWriteVo, userEntity);
        this.systemService.putActivityLog(request, articleWriteVo);
        if (articleWriteVo.getResult() == ArticleWriteResult.SUCCESS) {
            modelAndView.setViewName("redirect:/bbs/article/read/" + articleWriteVo.getIndex());
            this.addObjectsToHeader(modelAndView, this.bbsService, userEntity);
        } else {
            modelAndView.addObject("articleWriteVo", articleWriteVo);
            modelAndView.setViewName("bbs/article-write");
        }
        return modelAndView;
    }

    @RequestMapping(value = "best-article", method = RequestMethod.GET)
    public ModelAndView getBestArticle(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            HotArticleVo hotArticleVo,
            ModelAndView modelAndView
    ) {
        return this.getBestArticle(userEntity, 1, hotArticleVo, modelAndView);
    }

    @RequestMapping(value = "best-article/{page}", method = RequestMethod.GET)
    public ModelAndView getBestArticle(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            @PathVariable(name = "page", required = true) int page,
            HotArticleVo hotArticleVo,
            ModelAndView modelAndView
    ) {
        if (userEntity == null) {
            modelAndView.setViewName("redirect:/user/login?prev=/bbs/best-article/" + page);
            return modelAndView;
        }
        // listVo 값 설정
        hotArticleVo.setRequestPage(page);
        hotArticleVo.setResult(null);
        this.bbsService.listBoard(hotArticleVo, userEntity, StandardArticleLikeCount.BEST_ARTICLE_LIKE_COUNT);
        this.addObjectsToAside(modelAndView, this.bbsService, userEntity);
        this.addObjectsToHeader(modelAndView, this.bbsService, userEntity);
        modelAndView.addObject("boardListVo", hotArticleVo);
        modelAndView.addObject("type", "best");
        modelAndView.setViewName("bbs/article-like-count");
        return modelAndView;
    }

    @RequestMapping(value = "board/list/{boardId}", method = RequestMethod.GET)
    public ModelAndView getBoardList(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            @PathVariable(name = "boardId", required = true) String boardId,
            @RequestParam(value = "optionIndex", required = false) String optionInteger,
            BoardListVo boardListVo,
            ModelAndView modelAndView
    ) {
        return this.getBoardList(userEntity, boardId, optionInteger == null ? "0" : optionInteger, 1, boardListVo, modelAndView);
    }

    @RequestMapping(value = "board/list/{boardId}/{page}", method = RequestMethod.GET)
    public ModelAndView getBoardList(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            @PathVariable(name = "boardId", required = true) String boardId,
            @RequestParam(value = "optionIndex", required = false) String optionInteger,
            @PathVariable(name = "page", required = true) int page,
            BoardListVo boardListVo,
            ModelAndView modelAndView
    ) {
        if (userEntity == null) {
            modelAndView.setViewName("redirect:/user/login?prev=/bbs/board/list/" + boardId + "/" + page);
            return modelAndView;
        }
        // listVo 값 설정
        boardListVo.setId(boardId);
        boardListVo.setCollege(userEntity.getCollege());
        boardListVo.setRequestPage(page);
        boardListVo.setResult(null);
        int optionIndex = optionInteger == null ? 0 : Integer.parseInt(optionInteger);
        this.bbsService.listBoard(boardListVo, userEntity, optionIndex);
        this.addObjectsToAside(modelAndView, this.bbsService, userEntity);
        this.addObjectsToHeader(modelAndView, this.bbsService, userEntity);
        modelAndView.addObject("boardListVo", boardListVo);
        modelAndView.addObject("optionIndex", optionIndex);
        modelAndView.addObject("options", this.bbsService.getOptions(boardListVo));

        modelAndView.setViewName("bbs/board");
        return modelAndView;
    }

    @RequestMapping(value = "comment/delete", method = RequestMethod.POST)
    @ResponseBody
    public CommentDeleteVo postCommentDelete(
            HttpServletRequest request,
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            CommentDeleteVo commentDeleteVo
    ) {
        commentDeleteVo.setResult(null);
        this.bbsService.deleteComment(commentDeleteVo, userEntity);
        this.systemService.putActivityLog(request, commentDeleteVo);
        return commentDeleteVo;
    }

    @RequestMapping(value = "comment/write", method = RequestMethod.POST)
    @ResponseBody
    public CommentWriteVo postCommentWrite(
            HttpServletRequest request,
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            CommentWriteVo commentWriteVo
    ) {
        commentWriteVo.setResult(null);
        this.bbsService.writeComment(commentWriteVo, userEntity);
        this.systemService.putActivityLog(request, commentWriteVo);
        return commentWriteVo;

        // usage of TemplateEngine in java
//        JSONObject responseJson = new JSONObject();
//        responseJson.put("result", commentWriteVo.getResult());
//        if (commentWriteVo.getResult() == CommentWriteResult.SUCCESS) {
//            Context context = new Context();
//            ReadCommentDto readCommentDto = new ReadCommentDto();
//            readCommentDto.copyValuesOf(commentWriteVo);
//            readCommentDto.setUserNickname(userEntity.getNickname());
//            readCommentDto.setLikeCount(0);
//            context.setVariable("comment", readCommentDto);
//            context.setVariable("userEntity", userEntity);
//            String source = this.templateEngine.process("bbs/fragments/comment", context);
//            responseJson.put("source", source);
//        }
//        return responseJson.toString(); // return type : String
    }

    @RequestMapping(value = "hot-article", method = RequestMethod.GET)
    public ModelAndView getHotArticle(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            HotArticleVo hotArticleVo,
            ModelAndView modelAndView
    ) {
        return this.getHotArticle(userEntity, 1, hotArticleVo, modelAndView);
    }

    @RequestMapping(value = "hot-article/{page}", method = RequestMethod.GET)
    public ModelAndView getHotArticle(
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            @PathVariable(name = "page", required = true) int page,
            HotArticleVo hotArticleVo,
            ModelAndView modelAndView
    ) {
        if (userEntity == null) {
            modelAndView.setViewName("redirect:/user/login?prev=/bbs/hot-article/" + page);
            return modelAndView;
        }
        // listVo 값 설정
        hotArticleVo.setRequestPage(page);
        hotArticleVo.setResult(null);
        this.bbsService.listBoard(hotArticleVo, userEntity, StandardArticleLikeCount.HOT_ARTICLE_LIKE_COUNT);
        this.addObjectsToAside(modelAndView, this.bbsService, userEntity);
        this.addObjectsToHeader(modelAndView, this.bbsService, userEntity);
        modelAndView.addObject("boardListVo", hotArticleVo);
        modelAndView.addObject("type", "hot");
        modelAndView.setViewName("bbs/article-like-count");
        return modelAndView;
    }

    @RequestMapping(value = "like", method = RequestMethod.POST)
    @ResponseBody
    public LikeVo postLike(
            HttpServletRequest request,
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            LikeVo likeVo
    ) {
        likeVo.setResult(null);
        this.bbsService.like(likeVo, userEntity);
        this.systemService.putActivityLog(request, likeVo);
        return likeVo;
    }

    @RequestMapping(value = "scrap", method = RequestMethod.POST)
    @ResponseBody
    public ScrapVo postScrapAdd(
            HttpServletRequest request,
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            ScrapVo scrapVo
    ) {
        scrapVo.setResult(null);
        this.bbsService.scrap(scrapVo, userEntity);
        this.systemService.putActivityLog(request, scrapVo);
        return scrapVo;
    }

    @RequestMapping(value = "unlike", method = RequestMethod.POST)
    @ResponseBody
    public UnlikeVo postUnlike(
            HttpServletRequest request,
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            UnlikeVo unlikeVo
    ) {
        unlikeVo.setResult(null);
        this.bbsService.unlike(unlikeVo, userEntity);
        this.systemService.putActivityLog(request, unlikeVo);
        return unlikeVo;
    }

    @RequestMapping(value = "unscrap", method = RequestMethod.POST)
    @ResponseBody
    public UnscrapVo postUnscrap(
            HttpServletRequest request,
            @RequestAttribute(value = UserEntity.ATTRIBUTE_NAME, required = false) UserEntity userEntity,
            UnscrapVo unscrapVo
    ) {
        unscrapVo.setResult(null);
        this.bbsService.unscrap(unscrapVo, userEntity);
        this.systemService.putActivityLog(request, unscrapVo);
        return unscrapVo;
    }

}
