package model;

import java.util.HashMap;
import java.util.Map;

public class CommentStats {
    // 基础统计字段
    private long totalComments;      // 总评论数
    private long fakeComments;       // 虚假评论数
    private long realComments;       // 真实评论数
    private double fakeRate;         // 虚假率（百分比，保留1位小数）
    private double accuracy;         // 识别准确率
    private String batchId;          // 批次ID
    
    // 词云数据
    private Map<String, Integer> realWordCloud;  // 真实评论关键词及频率
    private Map<String, Integer> fakeWordCloud;  // 虚假评论关键词及频率

    // 空构造器
    public CommentStats() {
        this.realWordCloud = new HashMap<>();
        this.fakeWordCloud = new HashMap<>();
    }

    // Getters and Setters
    public long getTotalComments() { return totalComments; }
    public void setTotalComments(long totalComments) { this.totalComments = totalComments; }
    
    public long getFakeComments() { return fakeComments; }
    public void setFakeComments(long fakeComments) { this.fakeComments = fakeComments; }
    
    public long getRealComments() { return realComments; }
    public void setRealComments(long realComments) { this.realComments = realComments; }
    
    public double getFakeRate() { return fakeRate; }
    public void setFakeRate(double fakeRate) { this.fakeRate = fakeRate; }
    
    public double getAccuracy() { return accuracy; }
    public void setAccuracy(double accuracy) { this.accuracy = accuracy; }
    
    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
    
    
    public Map<String, Integer> getRealWordCloud() { return realWordCloud; }
    public void setRealWordCloud(Map<String, Integer> realWordCloud) { 
        this.realWordCloud = realWordCloud; 
    }
    
    public Map<String, Integer> getFakeWordCloud() { return fakeWordCloud; }
    public void setFakeWordCloud(Map<String, Integer> fakeWordCloud) { 
        this.fakeWordCloud = fakeWordCloud; 
    }
}