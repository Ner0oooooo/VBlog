package org.sang.service;

import org.sang.bean.Comment;
import org.sang.bean.CommentLike;
import org.sang.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Created by sang on 2023/10/05.
 */
@Service
@Transactional
public class CommentServiceImpl implements CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Override
    public int addComment(Comment comment) {
        return commentMapper.addComment(comment);
    }

    @Override
    public List<Comment> getCommentsByArticleId(Long articleId) {
        // 获取当前用户
        User currentUser = Util.getCurrentUser();
        // 检查当前用户是否是管理员
        boolean isAdmin = currentUser.getRoles().stream()
                .anyMatch(role -> role.getName().equals("ROLE_ADMIN"));

        if (isAdmin) {
            // 管理员可以查看该文章的所有评论
            return commentMapper.getCommentsByArticleId(articleId);
        } else {
            // 普通用户只能查看自己的评论
            return commentMapper.getCommentsByArticleIdAndUserId(articleId, currentUser.getId());
        }
    }

    @Override
    public Comment getCommentById(Long commentId) {
        // 检查用户是否为管理员
        boolean isAdmin = Util.getCurrentUser().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_超级管理员"));
        
        Comment comment = commentMapper.getCommentById(commentId);
        
        if (!isAdmin && comment != null && !comment.getUserId().equals(Util.getCurrentUser().getId())) {
            // 普通用户只能查看自己的评论
            return null;
        }
        
        return comment;
    }

    @Override
    public int updateCommentStatus(Long commentId, Integer status) {
        // 检查用户是否为管理员
        boolean isAdmin = Util.getCurrentUser().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_超级管理员"));
        
        if (!isAdmin) {
            // 普通用户只能修改自己的评论
            Comment comment = commentMapper.getCommentById(commentId);
            if (comment == null || !comment.getUserId().equals(Util.getCurrentUser().getId())) {
                return 0;
            }
        }
        
        return commentMapper.updateCommentStatus(commentId, status);
    }

    @Override
    public int deleteComment(Long commentId) {
        // 检查用户是否为管理员
        boolean isAdmin = Util.getCurrentUser().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_超级管理员"));
        
        if (!isAdmin) {
            // 普通用户只能删除自己的评论
            Comment comment = commentMapper.getCommentById(commentId);
            if (comment == null || !comment.getUserId().equals(Util.getCurrentUser().getId())) {
                return 0;
            }
        }
        
        return commentMapper.deleteComment(commentId);
    }

    @Override
    public int addCommentLike(CommentLike commentLike) {
        return commentMapper.addCommentLike(commentLike);
    }

    @Override
    public int deleteCommentLike(Long commentId, Long userId) {
        return commentMapper.deleteCommentLike(commentId, userId);
    }

    @Override
    public int getCommentLikeCount(Long commentId) {
        return commentMapper.getCommentLikeCount(commentId);
    }

    @Override
    public boolean isCommentLiked(Long commentId, Long userId) {
        int count = commentMapper.isCommentLiked(commentId, userId);
        return count > 0;
    }

    @Override
    public List<Comment> getAllComments(Integer page, Integer count, String keywords) {
        // 检查用户是否为管理员
        boolean isAdmin = Util.getCurrentUser().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_超级管理员"));
        
        if (!isAdmin) {
            // 普通用户不能访问此方法
            return null;
        }
        
        int start = (page - 1) * count;
        return commentMapper.getAllComments(start, count, keywords);
    }

    @Override
    public int getCommentCount(String keywords) {
        // 检查用户是否为管理员
        boolean isAdmin = Util.getCurrentUser().getAuthorities().stream()
                .anyMatch(authority -> authority.getAuthority().equals("ROLE_超级管理员"));
        
        if (!isAdmin) {
            // 普通用户不能访问此方法
            return 0;
        }
        
        return commentMapper.getCommentCount(keywords);
    }
}