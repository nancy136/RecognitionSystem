package view;

import java.awt.Color;
import java.awt.EventQueue;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.Shape;
import java.awt.Font;
import java.awt.Cursor;
import java.awt.RenderingHints;
import java.awt.BasicStroke;
import java.awt.geom.RoundRectangle2D;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.JLabel;
import javax.swing.ImageIcon;
import javax.swing.JTextField;
import javax.swing.JButton;
import javax.swing.JPasswordField;
import javax.swing.BorderFactory;
import javax.swing.JOptionPane;

import dao.AdminDao;
import model.Admin;

import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class LoginFrame extends JFrame {
    private static final long serialVersionUID = 1L;
    private JPanel contentPane;
    private JTextField accountField;
    private JPasswordField pwdField;
    private Image backgroundImg;
    
    // 用于存储当前登录的管理员信息
    public static Admin currentAdmin = null;

    public static void main(String[] args) {
        EventQueue.invokeLater(new Runnable() {
            public void run() {
                try {
                    LoginFrame frame = new LoginFrame();
                    frame.setVisible(true);
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
    }

    public LoginFrame() {
        // 加载背景图
        try {
            backgroundImg = new ImageIcon(getClass().getResource("/images/background.jpg")).getImage();
        } catch (Exception e) {
            backgroundImg = null;
        }

        // 窗口设置
        setTitle("电商虚假评论识别系统-登录");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(600, 400);
        setLocationRelativeTo(null);
        setResizable(false);

        // 背景面板
        contentPane = new JPanel() {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImg != null) {
                    g.drawImage(backgroundImg, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(245, 248, 250));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };
        contentPane.setBorder(new EmptyBorder(5, 5, 5, 5));
        contentPane.setLayout(null);
        setContentPane(contentPane);

        // 标题
        JLabel titleLabel = new JLabel("电商虚假评论识别系统");
        titleLabel.setFont(new Font("微软雅黑", Font.BOLD, 30));
        titleLabel.setForeground(Color.BLACK);
        titleLabel.setBounds(150, 40, 400, 40);
        contentPane.add(titleLabel);

        // 账号图标
        JLabel accountIconLabel = new JLabel();
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/account.png"));
            Image img = icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            accountIconLabel.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            accountIconLabel.setText("👤");
            accountIconLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            accountIconLabel.setForeground(new Color(100, 100, 100));
        }
        accountIconLabel.setBounds(150, 120, 30, 40);
        accountIconLabel.setHorizontalAlignment(JLabel.CENTER);
        contentPane.add(accountIconLabel);

        // 账号输入框
        accountField = new JTextField("请输入您的账号") {
            // ... 保持原有的美化代码 ...
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setStroke(new BasicStroke(2.0f));
                
                if (hasFocus()) {
                    g2.setColor(new Color(0, 120, 255));
                } else {
                    g2.setColor(new Color(150, 150, 150));
                }
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 15, 15);
                
                if (!hasFocus()) {
                    g2.setColor(new Color(200, 200, 200, 50));
                    g2.setStroke(new BasicStroke(1.0f));
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                }
                
                g2.dispose();
            }

            @Override
            public boolean contains(int x, int y) {
                Shape shape = new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                return shape.contains(x, y);
            }
        };
        
        accountField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        accountField.setBounds(180, 120, 250, 42);
        accountField.setOpaque(false);
        accountField.setBackground(new Color(255, 255, 255, 240));
        accountField.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        accountField.setForeground(Color.GRAY);
        accountField.setCaretColor(new Color(0, 120, 255));
        
        accountField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (accountField.getText().equals("请输入您的账号")) {
                    accountField.setText("");
                    accountField.setForeground(Color.BLACK);
                }
            }
            @Override
            public void focusLost(FocusEvent e) {
                if (accountField.getText().isEmpty()) {
                    accountField.setText("请输入您的账号");
                    accountField.setForeground(Color.GRAY);
                }
            }
        });
        contentPane.add(accountField);

        // 密码图标
        JLabel pwdIconLabel = new JLabel();
        try {
            ImageIcon icon = new ImageIcon(getClass().getResource("/images/pwd.png"));
            Image img = icon.getImage().getScaledInstance(20, 20, Image.SCALE_SMOOTH);
            pwdIconLabel.setIcon(new ImageIcon(img));
        } catch (Exception e) {
            pwdIconLabel.setText("🔒");
            pwdIconLabel.setFont(new Font("微软雅黑", Font.PLAIN, 16));
            pwdIconLabel.setForeground(new Color(100, 100, 100));
        }
        pwdIconLabel.setBounds(150, 190, 30, 40);
        pwdIconLabel.setHorizontalAlignment(JLabel.CENTER);
        contentPane.add(pwdIconLabel);

        // 密码输入框
        pwdField = new JPasswordField("请输入密码") {
            // ... 保持原有的美化代码 ...
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                
                g2.dispose();
                super.paintComponent(g);
            }

            @Override
            protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                g2.setStroke(new BasicStroke(2.0f));
                
                if (hasFocus()) {
                    g2.setColor(new Color(0, 120, 255));
                } else {
                    g2.setColor(new Color(150, 150, 150));
                }
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 15, 15);
                
                if (!hasFocus()) {
                    g2.setColor(new Color(200, 200, 200, 50));
                    g2.setStroke(new BasicStroke(1.0f));
                    g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                }
                
                g2.dispose();
            }

            @Override
            public boolean contains(int x, int y) {
                Shape shape = new RoundRectangle2D.Float(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                return shape.contains(x, y);
            }
        };
        
        pwdField.setFont(new Font("微软雅黑", Font.PLAIN, 16));
        pwdField.setBounds(180, 190, 250, 42);
        pwdField.setOpaque(false);
        pwdField.setBackground(new Color(255, 255, 255, 240));
        pwdField.setBorder(BorderFactory.createEmptyBorder(0, 15, 0, 15));
        pwdField.setForeground(Color.GRAY);
        pwdField.setCaretColor(new Color(0, 120, 255));
        
        pwdField.setEchoChar((char) 0);
        pwdField.setText("请输入密码");
        pwdField.setForeground(Color.GRAY);
        
        pwdField.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                String pwd = new String(pwdField.getPassword());
                if (pwd.equals("请输入密码")) {
                    pwdField.setText("");
                    pwdField.setForeground(Color.BLACK);
                    pwdField.setEchoChar('•');
                }
            }
            
            @Override
            public void focusLost(FocusEvent e) {
                String pwd = new String(pwdField.getPassword());
                if (pwd.isEmpty()) {
                    pwdField.setEchoChar((char) 0);
                    pwdField.setText("请输入密码");
                    pwdField.setForeground(Color.GRAY);
                } else {
                    pwdField.setEchoChar('•');
                }
            }
        });
        contentPane.add(pwdField);

        // 登录按钮
        JButton loginBtn = new JButton("登录") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(new Color(0, 90, 200));
                } else if (getModel().isRollover()) {
                    g2.setColor(new Color(30, 144, 255));
                } else {
                    g2.setColor(new Color(0, 120, 255));
                }
                
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 15, 15);
                
                g2.setColor(new Color(255, 255, 255, 50));
                g2.setStroke(new BasicStroke(1.0f));
                g2.drawRoundRect(1, 1, getWidth()-3, getHeight()-3, 13, 13);
                
                g2.dispose();
                super.paintComponent(g);
            }
            
            @Override
            protected void paintBorder(Graphics g) {
                // 不绘制边框
            }
        };
        
        loginBtn.setFont(new Font("微软雅黑", Font.BOLD, 18));
        loginBtn.setBounds(180, 260, 250, 45);
        loginBtn.setForeground(Color.WHITE);
        loginBtn.setFocusPainted(false);
        loginBtn.setBorderPainted(false);
        loginBtn.setContentAreaFilled(false);
        loginBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        
        // 添加登录事件
        loginBtn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doLogin();
            }
        });
        
        // 添加回车键登录
        pwdField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                doLogin();
            }
        });
        
        loginBtn.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                loginBtn.repaint();
            }
            @Override
            public void mouseExited(MouseEvent e) {
                loginBtn.repaint();
            }
        });
        
        contentPane.add(loginBtn);

        // 注册小字
        JLabel registerLabel = new JLabel("还没账号？注册一个吧");
        registerLabel.setFont(new Font("微软雅黑", Font.PLAIN, 12));
        registerLabel.setForeground(new Color(100, 100, 100));
        registerLabel.setBounds(350, 310, 130, 20);
        registerLabel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        registerLabel.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                // 打开注册窗口
                RegisterFrame registerFrame = new RegisterFrame();
                registerFrame.setVisible(true);
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                registerLabel.setForeground(new Color(0, 120, 255));
            }
            @Override
            public void mouseExited(MouseEvent e) {
                registerLabel.setForeground(new Color(100, 100, 100));
            }
        });
        contentPane.add(registerLabel);
    }
    
    /**
     * 执行登录操作
     */
    private void doLogin() {
        String account = accountField.getText().trim();
        String password = new String(pwdField.getPassword()).trim();
        
        // 验证输入
        if (account.isEmpty() || account.equals("请输入您的账号")) {
            JOptionPane.showMessageDialog(this, "请输入账号", "提示", JOptionPane.WARNING_MESSAGE);
            accountField.requestFocus();
            return;
        }
        
        if (password.isEmpty() || password.equals("请输入密码")) {
            JOptionPane.showMessageDialog(this, "请输入密码", "提示", JOptionPane.WARNING_MESSAGE);
            pwdField.requestFocus();
            return;
        }
        
        // 数据库验证
        AdminDao adminDao = new AdminDao();
        Admin admin = adminDao.selectAdmin(account, password);
        
        if (admin != null) {
            // 登录成功，保存当前登录用户
            currentAdmin = admin;
            
            JOptionPane.showMessageDialog(this, 
                "登录成功！欢迎 " + admin.getName(), 
                "成功", 
                JOptionPane.INFORMATION_MESSAGE);
            
            // 跳转到上传页面（MainFrame 或 Main）
            this.dispose(); // 关闭登录窗口
            
            // 打开主上传界面（这里用 MainFrame，你可以根据需要改成 Main）
            EventQueue.invokeLater(new Runnable() {
                public void run() {
                    try {
                        // 这里根据你的系统选择 Main 或 MainFrame
                        Main frame = new Main();
                        frame.setVisible(true);
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
            });
            
        } else {
            // 登录失败
            JOptionPane.showMessageDialog(this, 
                "账号或密码错误", 
                "登录失败", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
}