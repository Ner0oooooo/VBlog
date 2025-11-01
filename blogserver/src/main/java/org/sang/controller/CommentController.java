package org.sang.controller;

import org.sang.bean.Comment;
import org.sang.bean.CommentLike;
import org.sang.bean.RespBean;
import org.sang.bean.User;
import org.sang.service.CommentService;
import org.sang.utils.Util;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Created by sang on 2023/10/05.
 */
@RestController
@RequestMapping("/comment")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private UserService userService;

    /**
     * 添加评论
     *
     * @param comment 评论内容
     * @return RespBean
     */
    @RequestMapping(value = "/", method = RequestMethod.POST)
    public RespBean addComment(Comment comment) {
        User currentUser = Util.getCurrentUser();
        if (currentUser == null) {
            return new RespBean("error", "请先登录");
        }
        comment.setUserId(currentUser.getId());
        int result = commentService.addComment(comment);
        if (result > 0) {
            return new RespBean("success", "评论成功");
        } else {
            return new RespBean("error", "评论失败");
        }
    }

    /**
     * 根据文章ID获取评论列表
     *
     * @param articleId 文章ID
     * @return Map<String, Object>
     */
    @RequestMapping(value = "/article/{articleId}", method = RequestMethod.GET)
    public Map<String, Object> getCommentsByArticleId(@PathVariable Long articleId) {
        User currentUser = Util.getCurrentUser();
        List<Comment> comments;
        if (currentUser == null) {
            comments = null;
        } else if (userService.isAdmin(currentUser.getId())) {
            // 管理员获取所有评论
            comments = commentService.getCommentsByArticleId(articleId);
        } else {
            // 普通用户获取自己的评论
            comments = commentService.getCommentsByArticleIdAndUserId(articleId, currentUser.getId());
        }
        Map<String, Object> map = new HashMap<>();
        map.put("comments", comments);
        return map;
    }

    /**
     * 点赞评论
     *
     * @param commentId 评论ID
     * @return RespBean
     */
    @RequestMapping(value = "/like", method = RequestMethod.POST)
    public RespBean likeComment(@RequestParam Long commentId) {
        User currentUser = Util.getCurrentUser();
        if (currentUser == null) {
            return new RespBean("error", "请先登录");
        }
        CommentLike commentLike = new CommentLike();
        commentLike.setCommentId(commentId);
        commentLike.setUserId(currentUser.getId());
        int result = commentService.addCommentLike(commentLike);
        if (result > 0) {
            return new RespBean("success", "点赞成功");
        } else {
            return new RespBean("error", "点赞失败");
        }
    }

    /**
     * 取消点赞评论
     *
     * @param commentId 评论ID
     * @return RespBean
     */
    @RequestMapping(value = "/unlike", method = RequestMethod.POST)
    public RespBean unlikeComment(@RequestParam Long commentId) {
        User currentUser = Util.getCurrentUser();
        if (currentUser == null) {
            return new RespBean("error", "请先登录");
        }
        int result = commentService.deleteCommentLike(commentId, currentUser.getId());
        if (result > 0) {
            return new RespBean("success", "取消点赞成功");
        } else {
            return new RespBean("error", "取消点赞失败");
        }
    }

    /**
     * 根据评论ID获取评论
     *
     * @param commentId 评论ID
     * @return Comment
     */
    @RequestMapping(value = "/{commentId}", method = RequestMethod.GET)
    public Comment getCommentById(@PathVariable Long commentId) {
        User currentUser = Util.getCurrentUser();
        Comment comment = commentService.getCommentById(commentId);
        if (currentUser == null || (comment != null && !userService.isAdmin(currentUser.getId()) && !comment.getUserId().equals(currentUser.getId()))) {
            return null;
        }
        return comment;
    }

    /**
     * 更新评论
     *
     * @param commentId 评论ID
     * @param comment   评论内容
     * @return RespBean
     */
    @RequestMapping(value = "/{commentId}", method = RequestMethod.PUT)
    public RespBean updateComment(@PathVariable Long commentId, @RequestBody Comment comment) {
        User currentUser = Util.getCurrentUser();
        if (currentUser == null) {
            return new RespBean("error", "请先登录");
        }
        Comment existingComment = commentService.getCommentById(commentId);
        if (existingComment == null || (!userService.isAdmin(currentUser.getId()) && !existingComment.getUserId().equals(currentUser.getId()))) {
            return new RespBean("error", "没有权限修改该评论");
        }
        comment.setId(commentId);
        int result = commentService.updateComment(comment);
        if (result > 0) {
            return new RespBean("success", "修改成功");
        } else {
            return new RespBean("error", "修改失败");
        }
    }

    /**
     * 删除评论
     *
     * @param commentId 评论ID
     * @return RespBean
     */
    @RequestMapping(value = "/{commentId}", method = RequestMethod.DELETE)
    public RespBean deleteComment(@PathVariable Long commentId) {
        User currentUser = Util.getCurrentUser();
        if (currentUser == null) {
            return new RespBean("error", "请先登录");
        }
        Comment comment = commentService.getCommentById(commentId);
        if (comment == null || (!userService.isAdmin(currentUser.getId()) && !comment.getUserId().equals(currentUser.getId()))) {
            return new RespBean("error", "没有权限删除该评论");
        }
        int result = commentService.deleteComment(commentId);
        if (result > 0) {
            return new RespBean("success", "删除成功");
        } else {
            return new RespBean("error", "删除失败");
        }
    }

    /**
     * 获取评论点赞数
     *
     * @param commentId 评论ID
     * @return Map<String, Object>
     */
    @RequestMapping(value = "/like/count", method = RequestMethod.GET)
    public Map<String, Object> getCommentLikeCount(@RequestParam Long commentId) {
        int count = commentService.getCommentLikeCount(commentId);
        Map<String, Object> map = new HashMap<>();
        map.put("count", count);
        return map;
    }

    /**
     * 判断用户是否已经点赞了该评论
     *
     * @param commentId 评论ID
     * @return Map<String, Object>
     */
    @RequestMapping(value = "/like/isliked", method = RequestMethod.GET)
    public Map<String, Object> isCommentLiked(@RequestParam Long commentId) {
        User currentUser = Util.getCurrentUser();
        boolean isLiked = false;
        if (currentUser != null) {
            isLiked = commentService.isCommentLiked(commentId, currentUser.getId());
        }
        Map<String, Object> map = new HashMap<>();
        map.put("isLiked", isLiked);
        return map;
    }

    /**
     * 获取所有评论（管理端）
     *
     * @param page     页码
     * @param count    每页数量
     * @param keywords 关键词
     * @return Map<String, Object>
     */
    @RequestMapping(value = "/admin/all", method = RequestMethod.GET)
    public Map<String, Object> getAllComments(@RequestParam(value = "page", defaultValue = "1") Integer page,
                                              @RequestParam(value = "count", defaultValue = "10") Integer count,
                                              @RequestParam(value = "keywords", defaultValue = "") String keywords) {
        List<Comment> comments = commentService.getAllComments(page, count, keywords);
        int totalCount = commentService.getCommentCount(keywords);
        Map<String, Object> map = new HashMap<>();
        map.put("comments", comments);
        map.put("totalCount", totalCount);
        return map;
    }

    /**
     * 更新评论状态（显示/隐藏）
     *
     * @param commentId 评论ID
     * @param status    状态：0-隐藏，1-显示
     * @return RespBean
     */
    @RequestMapping(value = "/admin/status", method = RequestMethod.PUT)
    public RespBean updateCommentStatus(@RequestParam Long commentId, @RequestParam Integer status) {
        int result = commentService.updateCommentStatus(commentId, status);
        if (result > 0) {
            return new RespBean("success", "更新成功");
        } else {
            return new RespBean("error", "更新失败");
        }
    }

    /**
     * 删除评论
     *
     * @param commentId 评论ID
     * @return RespBean
     */
    @RequestMapping(value = "/admin/delete", method = RequestMethod.DELETE)
    public RespBean deleteComment(@RequestParam Long commentId) {
        int result = commentService.deleteComment(commentId);
        if (result > 0) {
            return new RespBean("success", "删除成功");
        } else {
            return new RespBean("error", "删除失败");
        }
    }
}