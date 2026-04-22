package model;

import java.util.List;

/**
 * 评论+图片真实性分析结果实体
 */
public class AnalysisResult {
    // 评论内容
    private String commentContent;
    // 评论真实性：1=真实，0=虚假
    private Integer commentReal;
    // 综合真实性（评论+图片）：1=真实，0=虚假
    private Integer comprehensiveReal;
    // 图片分析结果列表
    private List<ImageAnalysisResult> imageResults;
    // 批次ID
    private String batchId;

    // 图片分析结果内部类
    public static class ImageAnalysisResult {
        private String imagePath;    // 图片路径
        private Integer imageReal;   // 图片真实性：1=真实，0=虚假
        private String reason;       // 判定原因

        // 构造器
        public ImageAnalysisResult(String imagePath, Integer imageReal, String reason) {
            this.imagePath = imagePath;
            this.imageReal = imageReal;
            this.reason = reason;
        }

        // Getters
        public String getImagePath() { return imagePath; }
        public Integer getImageReal() { return imageReal; }
        public String getReason() { return reason; }
    }

    // 构造器
    public AnalysisResult(String commentContent, Integer commentReal, 
                          Integer comprehensiveReal, List<ImageAnalysisResult> imageResults) {
        this.commentContent = commentContent;
        this.commentReal = commentReal;
        this.comprehensiveReal = comprehensiveReal;
        this.imageResults = imageResults;
    }

    // Getters and Setters
    public String getCommentContent() { return commentContent; }
    public Integer getCommentReal() { return commentReal; }
    public Integer getComprehensiveReal() { return comprehensiveReal; }
    public List<ImageAnalysisResult> getImageResults() { return imageResults; }
    
    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
}