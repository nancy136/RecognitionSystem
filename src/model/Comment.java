package model;

import java.sql.Timestamp;
import java.util.List;

public class Comment {
    private int id;
    private String content;  // 评论内容
    private Timestamp createdAt;
    private List<CommentImage> images;  // 关联的图片列表
    private Integer commentReal;       // 对应comment_real
    private Integer comprehensiveReal; // 对应comprehensive_real
    private String batchId;             // 新增：批次ID
    private Integer userId; 
    
    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }

    public List<CommentImage> getImages() { return images; }
    public void setImages(List<CommentImage> images) { this.images = images; }
    
 // Getters and Setters（补充新增字段）
    public Integer getCommentReal() { return commentReal; }
    public void setCommentReal(Integer commentReal) { this.commentReal = commentReal; }

    public Integer getComprehensiveReal() { return comprehensiveReal; }
    public void setComprehensiveReal(Integer comprehensiveReal) { this.comprehensiveReal = comprehensiveReal; }
    
    // 新增：batchId 的 getter/setter
    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
    
    public Integer getUserId() { return userId; }
    public void setUserId(Integer userId) { this.userId = userId; }
}
