package view;

import java.awt.EventQueue;
import java.awt.Dimension;
import javax.swing.JDialog;  // 改为导入 JDialog
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JTabbedPane;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JButton;
import java.awt.Font;
import java.awt.Color;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JTextArea;
import java.awt.BorderLayout;

// JFreeChart导入
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PiePlot;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.chart.title.TextTitle;

// 词云相关导入
import java.util.*;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;

import dao.CommentStatsDao;
import model.CommentStats;

public class Result extends JDialog {  // 改为继承 JDialog

    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTabbedPane tabbedPane;
    
    private CommentStats commentStats; 
    private CommentStatsDao statsDao;
    private String batchId;  // 批次ID

    // 无参构造器（用于显示全局统计）- 改为接收父窗口
    public Result(JFrame parent) {
        super(parent, "电商虚假评论识别系统 - 全局分析结果", true); // true 表示模态
        this.statsDao = new CommentStatsDao();
        this.commentStats = statsDao.getCommentStats();
        this.batchId = null;
        initUI();
    }
    
    // 带批次ID的构造器（用于显示指定批次的统计）- 改为接收父窗口
    public Result(JFrame parent, String batchId) {
        super(parent, "电商虚假评论识别系统 - 批次分析结果", true); // true 表示模态
        this.statsDao = new CommentStatsDao();
        this.batchId = batchId;
        this.commentStats = statsDao.getCommentStatsByBatchId(batchId);
        initUI();
        
        // 在标题中显示批次ID（保持原有风格）
        setTitle("电商虚假评论识别系统 - 批次分析结果 (批次ID: " + batchId + ")");
    }
    
    private void initUI() {
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);  // 改为 DISPOSE_ON_CLOSE
        setSize(1000, 550); 
        setLocationRelativeTo(getParent()); // 相对于父窗口居中

        contentPane = new JPanel();
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        contentPane.setLayout(new BoxLayout(contentPane, BoxLayout.Y_AXIS));
        setContentPane(contentPane);
        
        // 创建TabbedPane
        tabbedPane = new JTabbedPane(JTabbedPane.TOP);
        tabbedPane.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        
        // 添加各个标签页
        addOverallStatsTab();
        addWordCloudTab();
        contentPane.add(tabbedPane);
    }
    
    /**
     * 刷新数据（供外部调用，重新从数据库加载数据并更新界面）
     */
    public void refreshStats() {
        if (batchId != null) {
            this.commentStats = statsDao.getCommentStatsByBatchId(batchId);
        } else {
            this.commentStats = statsDao.getCommentStats();
        }
        // 移除原有标签页并重新创建
        tabbedPane.removeAll();
        addOverallStatsTab();
        addWordCloudTab();
        tabbedPane.revalidate();
        tabbedPane.repaint();
    }
    
    /**
     * 添加总体统计标签页
     */
    private void addOverallStatsTab() {
        JPanel statsPanel = new JPanel();
        statsPanel.setLayout(null);
        statsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("总体数据统计" + (batchId != null ? " (当前批次)" : ""));
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setBounds(10, 10, 300, 30);
        statsPanel.add(titleLabel);
        
        // 如果有批次ID，显示批次信息
        if (batchId != null) {
            JLabel batchLabel = new JLabel("批次ID: " + batchId);
            batchLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
            batchLabel.setForeground(Color.GRAY);
            batchLabel.setBounds(320, 15, 400, 20);
            statsPanel.add(batchLabel);
        }
        
        // 计算卡片间距和位置
        int cardWidth = 140;
        int cardHeight = 76;
        int startX = 10;
        int y = 50;
        int horizontalSpacing = 20;
        
        // 格式化数据显示
        String totalComments = String.format("%,d", commentStats.getTotalComments());
        String fakeComments = String.format("%,d", commentStats.getFakeComments());
        String realComments = String.format("%,d", commentStats.getRealComments());
        String fakeRate = String.format("%.1f%%", commentStats.getFakeRate());
        double accuracyValue = 100.0 - commentStats.getFakeRate();
        String accuracy = String.format("%.1f%%", accuracyValue);
        
        // 第一行：五个统计卡片
        JPanel card1 = createStatCard("总评论数", totalComments, startX, y, new Color(70, 130, 180));
        JPanel card2 = createStatCard("虚假评论数", fakeComments, startX + cardWidth + horizontalSpacing, y, new Color(220, 20, 60));
        JPanel card3 = createStatCard("真实评论数", realComments, startX + 2 * (cardWidth + horizontalSpacing), y, new Color(34, 139, 34));
        JPanel card4 = createStatCard("虚假率", fakeRate, startX + 3 * (cardWidth + horizontalSpacing), y, new Color(255, 140, 0));
        JPanel card5 = createStatCard("准确率", accuracy, startX + 4 * (cardWidth + horizontalSpacing), y, new Color(46, 139, 87));
        
        statsPanel.add(card1);
        statsPanel.add(card2);
        statsPanel.add(card3);
        statsPanel.add(card4);
        statsPanel.add(card5);
        
        // 第二行：左边饼图，右边分析结论
        int chartY = y + cardHeight + 30;
        int chartWidth = 450;
        int chartHeight = 250;
        
        // 左边：饼图
        JPanel pieChartPanel = createPieChartPanel("真实与虚假评论对比", 10, chartY, chartWidth, chartHeight);
        statsPanel.add(pieChartPanel);
        
        // 右边：分析结论与建议
        JPanel conclusionPanel = new JPanel();
        conclusionPanel.setBounds(chartWidth + 30, chartY, 450, 250);
        conclusionPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        conclusionPanel.setLayout(new BorderLayout());
        conclusionPanel.setBackground(Color.WHITE);
        JLabel conclusionTitle = new JLabel("分析结论与建议");
        conclusionTitle.setFont(new Font("微软雅黑", Font.BOLD, 16));
        conclusionTitle.setForeground(new Color(0, 102, 204));
        conclusionPanel.add(conclusionTitle, BorderLayout.NORTH);
        JTextArea conclusionText = new JTextArea();
        conclusionText.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        conclusionText.setLineWrap(true);
        conclusionText.setWrapStyleWord(true);
        conclusionText.setEditable(false);
        conclusionText.setBackground(Color.WHITE);
        
        // 动态生成结论
        String conclusion = generateConclusion();
        conclusionText.setText(conclusion);
        
        JScrollPane scrollPane = new JScrollPane(conclusionText);
        scrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED);
        conclusionPanel.add(scrollPane, BorderLayout.CENTER);
        statsPanel.add(conclusionPanel);
        
        tabbedPane.addTab("可视化统计", null, statsPanel, "查看总体统计数据");
    }
    
    /**
     * 生成分析结论
     */
    private String generateConclusion() {
        StringBuilder sb = new StringBuilder();
        double fakeRate = commentStats.getFakeRate();
        long total = commentStats.getTotalComments();
        long real = commentStats.getRealComments();
        long fake = commentStats.getFakeComments();
        
        sb.append("【分析总结】\n");
        sb.append("• 本次分析共 ").append(total).append(" 条评论\n");
        sb.append("• 其中真实评论 ").append(real).append(" 条\n");
        sb.append("• 虚假评论 ").append(fake).append(" 条\n");
        sb.append("• 虚假率为 ").append(String.format("%.1f", fakeRate)).append("%\n\n");
        
        // 根据虚假率给出动态建议
        if (fakeRate > 30) {
            sb.append("【预警】虚假率较高（>30%），建议：\n");
            sb.append("   • 人工复核可疑评论\n");
            sb.append("   • 检查是否存在批量刷评行为\n");
            sb.append("   • 对该批次商品重点关注\n");
            sb.append("   • 考虑下架高风险商品\n");
        } else if (fakeRate > 15) {
            sb.append("【提示】虚假率中等（15%-30%），建议：\n");
            sb.append("   • 随机抽取30%的评论进行人工复核\n");
            sb.append("   • 加强后续审核力度\n");
            sb.append("   • 对可疑评论进行标记\n");
        } else {
            sb.append("【良好】虚假率较低（<15%），评论质量可靠\n");
            sb.append("   • 可作为优质评论参考\n");
            sb.append("   • 保持现有审核机制\n");
            sb.append("   • 可将真实评论用于商品推广\n");
        }
        
        return sb.toString();
    }
    

    
    /**
     * 创建统计卡片
     */
    private JPanel createStatCard(String title, String value, int x, int y, Color color) {
        JPanel card = new JPanel();
        card.setBounds(x, y, 140, 76);
        card.setLayout(null);
        card.setBorder(BorderFactory.createLineBorder(color, 2));
        card.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("微软雅黑", Font.PLAIN, 14));
        titleLabel.setBounds(10, 10, 120, 20);
        titleLabel.setForeground(Color.GRAY);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("微软雅黑", Font.BOLD, 20));
        valueLabel.setBounds(10, 35, 120, 30);
        valueLabel.setForeground(color);
        
        card.add(titleLabel);
        card.add(valueLabel);
        
        return card;
    }
    
    /**
     * 创建饼图面板（带数据和百分比标签）
     */
    private JPanel createPieChartPanel(String title, int x, int y, int width, int height) {
        // 创建饼图数据集
        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        
        // 计算真实和虚假的数量
        long realCount = commentStats.getRealComments();
        long fakeCount = commentStats.getFakeComments();
        
        // 使用简洁的标签：只显示类别名
        dataset.setValue("真实评论", realCount);
        dataset.setValue("虚假评论", fakeCount);
        
        // 创建饼图
        JFreeChart chart = ChartFactory.createPieChart(
            title,
            dataset,
            true,
            true,
            false
        );
        
        // 设置标题字体
        chart.getLegend().setItemFont(new Font("微软雅黑", Font.PLAIN, 12));
        chart.setTitle(new TextTitle(title, new Font("微软雅黑", Font.BOLD, 16)));
        
        // 设置饼图属性
        PiePlot<String> plot = (PiePlot<String>) chart.getPlot();
        plot.setLabelFont(new Font("微软雅黑", Font.PLAIN, 12));
        plot.setNoDataMessage("无数据可用");
        plot.setCircular(true);
        plot.setLabelGap(0.02);
        
        // 设置颜色
        plot.setSectionPaint("真实评论", new Color(34, 139, 34));  // 真实评论-绿色
        plot.setSectionPaint("虚假评论", new Color(220, 20, 60));  // 虚假评论-红色
        
        // 显示百分比标签 - 简洁格式：只显示百分比
        plot.setLabelGenerator(new org.jfree.chart.labels.StandardPieSectionLabelGenerator(
            "{2}",  // 只显示百分比
            java.text.NumberFormat.getNumberInstance(),
            new java.text.DecimalFormat("0.0%")
        ));
        
        // 移除阴影效果
        plot.setShadowPaint(null);
        plot.setShadowXOffset(0);
        plot.setShadowYOffset(0);
        
        // 创建图表面板
        ChartPanel chartPanel = new ChartPanel(chart) {
            private static final long serialVersionUID = 1L;
            
            @Override
            public void paintComponent(Graphics g) {
                g.clearRect(0, 0, getWidth(), getHeight());
                super.paintComponent(g);
            }
        };
        chartPanel.setBounds(x, y, width, height);
        chartPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        chartPanel.setRefreshBuffer(true);
        
        return chartPanel;
    }
    
    /**
     * 添加词云标签页
     */
    private void addWordCloudTab() {
        JPanel wordCloudPanel = new JPanel();
        wordCloudPanel.setLayout(null);
        wordCloudPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel titleLabel = new JLabel("评论关键词分析" + (batchId != null ? " (当前批次)" : ""));
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 18));
        titleLabel.setBounds(10, 10, 300, 30);
        wordCloudPanel.add(titleLabel);
        
        // 创建真实评论词云
        JPanel realWordCloudPanel = createDynamicWordCloudPanel(
            "真实评论高频词", 50, 50, 400, 250, 
            commentStats.getRealWordCloud(), true
        );
        wordCloudPanel.add(realWordCloudPanel);
        
        // 创建虚假评论词云
        JPanel fakeWordCloudPanel = createDynamicWordCloudPanel(
            "虚假评论高频词", 500, 50, 400, 250, 
            commentStats.getFakeWordCloud(), false
        );
        wordCloudPanel.add(fakeWordCloudPanel);
        
        // 添加说明文本
        JTextArea explanationText = new JTextArea();
        explanationText.setBounds(50, 320, 850, 100);
        explanationText.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        explanationText.setLineWrap(true);
        explanationText.setWrapStyleWord(true);
        explanationText.setEditable(false);
        explanationText.setBackground(new Color(240, 240, 240));
        explanationText.setText("词云分析说明：\n"
                + "• 真实评论中常见词汇：描述产品实际使用体验、具体功能特点的词汇\n"
                + "• 虚假评论中常见词汇：过度夸张的形容词、重复的营销用语、缺乏具体细节的描述\n"
                + "• 词云大小表示词汇在评论中出现的频率，越大表示出现次数越多");
        wordCloudPanel.add(explanationText);       
               
        tabbedPane.addTab("词云分析", null, wordCloudPanel, "查看评论关键词分析");
    }
    
    /**
     * 创建动态词云面板
     */
    private JPanel createDynamicWordCloudPanel(String title, int x, int y, int width, int height, 
                                               Map<String, Integer> wordMap, boolean isReal) {
        JPanel panel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                
                // 设置抗锯齿
                g2d.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, 
                                   java.awt.RenderingHints.VALUE_ANTIALIAS_ON);
                
                // 绘制背景
                g2d.setColor(isReal ? new Color(230, 255, 230) : new Color(255, 230, 230));
                g2d.fillRect(0, 0, getWidth(), getHeight());
                
                // 绘制标题
                g2d.setColor(Color.BLACK);
                g2d.setFont(new Font("微软雅黑", Font.BOLD, 14));
                g2d.drawString(title, 10, 20);
                
                // 如果没有关键词数据，显示提示
                if (wordMap == null || wordMap.isEmpty()) {
                    g2d.setColor(Color.GRAY);
                    g2d.setFont(new Font("微软雅黑", Font.PLAIN, 16));
                    g2d.drawString("暂无关键词数据", 120, 130);
                    return;
                }
                
                // 将词频映射转换为列表并排序
                List<Map.Entry<String, Integer>> wordList = new ArrayList<>(wordMap.entrySet());
                wordList.sort((a, b) -> b.getValue().compareTo(a.getValue()));
                
                // 只取前15个词
                int wordCount = Math.min(15, wordList.size());
                Random random = new Random();
                
                // 预定义位置，避免重叠（简化版）
                int[][] positions = {
                    {100, 80}, {200, 120}, {300, 90}, {150, 180}, {250, 200},
                    {80, 150}, {350, 160}, {120, 220}, {280, 70}, {180, 140},
                    {320, 200}, {60, 200}, {220, 170}, {380, 120}, {140, 60}
                };
                
                for (int i = 0; i < wordCount; i++) {
                    Map.Entry<String, Integer> entry = wordList.get(i);
                    String word = entry.getKey();
                    int frequency = entry.getValue();
                    
                    // 根据频率计算字体大小（12-28px）
                    int fontSize = 12 + Math.min(16, frequency * 2);
                    g2d.setFont(new Font("微软雅黑", Font.BOLD, fontSize));
                    
                    // 随机颜色
                    Color color;
                    if (isReal) {
                        color = new Color(0, 100 + random.nextInt(100), 0);
                    } else {
                        color = new Color(150 + random.nextInt(100), 0, 0);
                    }
                    g2d.setColor(color);
                    
                    // 使用预定义位置
                    int posX = positions[i % positions.length][0];
                    int posY = positions[i % positions.length][1];
                    
                    g2d.drawString(word, posX, posY);
                }
            }
        };
        
        panel.setBounds(x, y, width, height);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(isReal ? new Color(34, 139, 34) : new Color(220, 20, 60), 2),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        return panel;
    }
    

}