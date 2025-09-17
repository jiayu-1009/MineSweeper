import java.util.Calendar;
import java.util.GregorianCalendar;
import java.util.Random;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
public class MineSweeper {
//公共变量区
public headPanel hp;//头部，显示计时信息什么的，还有一个提示按钮
public GamePanel gp;//游戏部分 就是中间部分 扫雷的那些小方块什么的
public bottomPanel bp;//底部 一些控制按钮
public JFrame myFrame;//设置为全局变量是因为可以动态改变大小
    MineSweeper(){
    	myFrame=new JFrame("扫雷游戏");
        gp=new GamePanel(20, 20);//默认大小为20*20的雷区
        hp=new headPanel();
        bp=new bottomPanel();

        myFrame.getContentPane().add(hp,BorderLayout.NORTH);
        myFrame.getContentPane().add(gp,BorderLayout.CENTER);
        myFrame.getContentPane().add(bp,BorderLayout.SOUTH);
        myFrame.setVisible(true);
        myFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        JOptionPane.showMessageDialog(null,"嗨~，这是我们小组制作的扫雷程序\n左键开启，右键放旗子,默认是大小是20*20，\n可以自定义大小，但雷的数量固定占1/10","欢迎！！！",JOptionPane.PLAIN_MESSAGE);
        /*调整gp、hp、bp的布局，分别为north，center，south*/        
        /*添加元素，设置窗体大小，并设置窗体可见，设置最大化最小化与关闭 */
    }
    public static void main(String[] args){
        
        MineSweeper m=new MineSweeper();
    }
 class GamePanel extends JPanel {//周耀媛 与 李赫祥
    int det=10;
     int rows, cols, bombCount,flagNum,btnCount;
     final int BLOCKWIDTH = 20;
     final int BLOCKHEIGHT = 20;
     JLabel[][] label;  //可以当作是地图块
     boolean[][] state; //记录是否有雷,false是没有
     Btn[][] btns;      //可以点击的雷区
     byte[][] click;    //记录被点击的情况
     static ImageIcon flag = new ImageIcon("src/flag.jpg"); //旗子的图片
     static ImageIcon bomb = new ImageIcon("./src/mine.jpg");//炸弹的图片
     static ImageIcon lucency = new ImageIcon("./src/null.png");//透明图片 用来两次右键时取消放置（其实就是换个图片）旗子
     /*图片我自己找 */
    
     /* 构造雷区 */
    public GamePanel(int row, int col) {
        rows = row;/* 行数 */
        cols = col;/* 列数 */
        bombCount = rows * cols / 10; /* 地雷数 */
        flagNum = bombCount;/* 标记数（用于插旗） */
        btnCount=rows * cols;
        label = new JLabel[rows][cols]; 
        state = new boolean[rows][cols];/* 用于存储是否有地雷 */
        btns = new Btn[rows][cols];
        click = new byte[rows][cols];/* 用于存储按钮点击状态（0-未点击，1-已点击，2-未点击但周围有雷，3-插旗） */
        setLayout(null);
        myFrame.setBounds(500,100,rows*BLOCKWIDTH+40,cols*BLOCKWIDTH+110);
    }

    public void initLable() { 
        /*绘制地图，即lable，最初设置为不可见 */
        if(rows>=15){
        	myFrame.setBounds(500,100,rows*BLOCKWIDTH+40,cols*BLOCKWIDTH+110);
        	det=10;}
        else{myFrame.setBounds(500,100,15*BLOCKWIDTH+40,cols*BLOCKWIDTH+110);
         det=10+(15*BLOCKWIDTH-rows*BLOCKWIDTH)/2;
        }
    	
        for (int i = 0; i < rows; i++) {
            for (int j = 0; j < cols; j++) {
                JLabel block = new JLabel("", JLabel.CENTER);
                block.setBounds(i * BLOCKWIDTH+det, j * BLOCKHEIGHT, BLOCKWIDTH, BLOCKHEIGHT);
                //block.setBackground(Color.GRAY);// the surface is gray ,and the inside is dark_gray
                block.setBorder(BorderFactory.createBevelBorder(1));//设置了一个的凹陷边框
                block.setVisible(false);
                add(block);
                label[i][j] = block;
            }
        }
    }
    private void randomBomb() {
    /* 随机放置地雷，对应的lable里放炸弹图片，state记录信息 */
    Random rand = new Random();
    for (int i = 0; i < bombCount; i++) {
        int random_row = rand.nextInt(rows);
        int random_col = rand.nextInt(cols);
        if(state[random_row][random_col] ==false){ 
           label[random_row][random_col].setIcon(bomb);
            state[random_row][random_col] = true;}
            else{i--;}//查重
        
    }
    }
    private void writeNumber() {
        /* 绘制lable的数字（每一个lable都会记录周围有几个炸弹） */
        int count = 0;// 统计标志数
        for (int i = 0; i < rows; ++i) {
            for (int j = 0; j < cols; ++j) {
            	count=0;//zyy你忘记再次设为零了！！！！
                if (!state[i][j]) {
                    if (i < rows-1&&state[i + 1][j]== true )// 1
                        count++;
                    if (i > 0&&state[i - 1][j]== true )// 2
                        count++;
                    if (j < cols-1&&state[i][j + 1] ==true)// 3
                        count++;
                    if (j > 0&&state[i][j - 1] ==true)// 4 
                        count++;
                    if (i < rows-1 && j < cols-1&&state[i + 1][j + 1] ==true  )// 5
                        count++;
                    if (i > 0 && j > 0&&state[i - 1][j - 1] ==true)// 6
                        count++;
                    if (i < rows-1 && j > 0&&state[i + 1][j - 1] ==true)// 7
                        count++;
                    if (i > 0 && j < cols-1&&state[i - 1][j + 1] ==true)// 8
                        count++;
                    // 抱歉，我知道这样很傻，但是能力有限……
                }
                if (count > 0) {
                    click[i][j] = 2;
                    label[i][j].setText(String.valueOf(count));
                }
            }
        }

    }
    
    private void drawBtn() {
        /* 绘制按钮，buttons，最初设置为可见，但不可点击*/
        for (int i = 0; i < rows; ++i) {
            for (int j = 0; j < cols; ++j) {
                Btn button = new Btn();
                button.i = i;
                button.j = j;
                btns[i][j] = button;
                button.setBounds(i * BLOCKWIDTH+det, j * BLOCKHEIGHT, BLOCKWIDTH, BLOCKHEIGHT);
                button.setBackground(Color.gray);// the surface is gray ,and the inside is dark_gray
                button.setBorder(BorderFactory.createBevelBorder(0));
                button.addMouseListener(new mouse());
                add(button);
                
            }
        }

    }
    /* 点击这个雷区 */
    private void open(Btn b){
       
        //if /* 踩雷，弹窗 gameover ，同时调用 showbomb方法*/
        //else /* 没有踩雷,调用subopen方法 */
        if(state[b.i][b.j]==true){label[b.i][b.j].setBackground(Color.RED);showBomb();JOptionPane.showMessageDialog(null,"你踩到地雷了！","游戏结束",JOptionPane.PLAIN_MESSAGE);}
        else{subopen(b);}
    }
    /* 递归打开周边雷区 */
    private void subopen(Btn b){
        int[] listi={1,1,1,-1,-1,-1,0,0};
        int[] listj={0,-1,1,0,-1,1,1,-1};//下课后改一下，就完美了
        int i,j;
        if(state[b.i][b.j]==true){} /*有雷的，不能打开 */
        else if(click[b.i][b.j]==3||click[b.i][b.j]==1){}   /* 打开过的和插旗的，不用打开 */
        else{
            btns[b.i][b.j].setVisible(false);
            label[b.i][b.j].setVisible(true); 
            btnCount--;
                /* 打开当前这个按钮 */
            if(click[b.i][b.j]==2){click[b.i][b.j]=1;/* 周围有雷的，只打开它 */}
            else{click[b.i][b.j]=1;
                /* 递归检测周边八个按钮 */
            for(int n=0;n<8;n++){
                i=listi[n]+b.i;
                j=listj[n]+b.j;
                               if(i>=0&&i<gp.rows&&j>=0&&j<gp.cols){
                    subopen(btns[i][j]);
                            	}
                }
        }   
        if(btnCount==flagNum){JOptionPane.showMessageDialog(null,"you win!!!!","wow!",JOptionPane.PLAIN_MESSAGE);hp.time.stop();}
    } 
            }

    /* 插旗 */
    private void placeFlag(Btn b){
        
    	if(click[b.i][b.j]==3){	
            /* 插过旗的，再点一次取消 */
        	if(label[b.i][b.j].getText() == "[0-9]") { click[b.i][b.j] = 2;}
            else {click[b.i][b.j] = 0;}
        	b.setIcon(lucency);
        	hp.countFlag++;
        }
    	else if(hp.countFlag>0){
        	/* 判断旗子数目是否大于零 */
            click[b.i][b.j]=3;/* 未插旗的，插旗 */
        	b.setIcon(flag);
        	hp.countFlag--;			
   
            
            if(hp.countFlag==0) {/*旗全部插完了，检测一下是否游戏结束*/
            	boolean flagstate = true;
                for(int i = 0;i < rows; ++i){
                    for(int j = 0;j < cols; ++j){
                        if (click[i][j] != 3 && state[i][j]) { flagstate = false;i=rows-1;j=cols-1;}
                    }
                }
                if(flagstate) {JOptionPane.showMessageDialog(null,"您成功了","游戏结束",JOptionPane.PLAIN_MESSAGE);hp.time.stop();}
                else {
                    JOptionPane.showMessageDialog(null,"旗子用完了","至少有一个旗子放错位置了",JOptionPane.PLAIN_MESSAGE);
                    
                    	    }
            }
        }
       
    }
    /* 显示雷区 */
    public void showBomb(){
        for(int i=0;i<gp.rows;i++){
            for(int j=0;j<gp.cols;j++){
                btns[i][j].setVisible(false);/* 把所有button设为不可见 */
                label[i][j].setVisible(true);/* 把所有lable设为可见 */
            }
        }        
    }
    public void trick(){
        /*在button中找到一个没有被点击过且是炸弹的，把它颜色设为黄色,给它标上旗子 */
    	try {
            Random rand = new Random();
    	    for (int i = 0; i < 1000; i++) {
    	        int random_row = rand.nextInt(rows);
    	        int random_col = rand.nextInt(cols);
    	        if(state[random_row][random_col] ==true&&click[random_row][random_col]!=3){ 
                    btns[random_row][random_col].setBackground(Color.yellow);
                placeFlag(btns[random_row][random_col]);
    	        break;
    	    }
        }
        } catch (Exception e) {
            // TODO: handle exception
        }
    	
    }
    public void gp_start(){
        removeAll();
        bombCount = rows * cols / 10; /* 地雷数 */
        flagNum = bombCount;/* 标记数（用于插旗） */
        btnCount=rows * cols;
        label = new JLabel[rows][cols]; 
        state = new boolean[rows][cols];/* 用于存储是否有地雷 */
        btns = new Btn[rows][cols];
        click = new byte[rows][cols];/* 用于存储按钮点击状态（0-未点击，1-已点击，2-未点击但周围有雷，3-插旗） */
        initLable();
        randomBomb();
        writeNumber();
        drawBtn();
        repaint();


    }
}
class mouse implements  MouseListener{
    public void mouseClicked(MouseEvent e) {
    	Btn b= (Btn)e.getSource();
        if (e.getButton() == MouseEvent.BUTTON1)//鼠标左键
            gp.open(b);// 打开，显示周边数字/爆炸
        if (e.getButton() == MouseEvent.BUTTON3)//鼠标右键
            gp.placeFlag(b);
    }
    
    public void mousePressed(MouseEvent e) {}; 
    public void mouseReleased(MouseEvent e) {};
    public void mouseEntered(MouseEvent e) {}; 
    public void mouseExited(MouseEvent e) {}; 
}
 
 class headPanel extends JPanel{//俞力菲
 JLabel clock;//开始游戏后的计时器
 public Timer time;
 int mm=0,ss=0;

 JLabel flagPicture;//开始游戏后记录剩余旗子数目
 public JLabel flagNum;
 int countFlag=0;
    Image light=new ImageIcon("src/light.png").getImage().getScaledInstance(gp.BLOCKHEIGHT, gp.BLOCKWIDTH, Image.SCALE_DEFAULT);
    ImageIcon llight=new ImageIcon(light);
 JButton lightPicture;//提示按钮，小灯泡形状的
 
 JLabel lightNum;
 int countLight=0;//有三次提示机会


    public headPanel(){
        /*添加各元素，设置布局，其中 clock与 flag 最初值为0 */
        clock=new JLabel("");
        clock.setFont(new Font("微软雅黑", Font.BOLD, 12));
		clock.setForeground(new Color(91, 114, 124));
        
        flagPicture=new JLabel("旗");
        flagNum=new JLabel(Integer.toString(countFlag));

        lightPicture=new JButton(llight);
         lightPicture.setBorder(BorderFactory.createBevelBorder(0));
         //设置边框为空
        
        lightNum=new JLabel("剩余提示次数："+Integer.toString(countLight));
        lightPicture.addActionListener(new gettrick());
        time=new Timer(1000,new ActionListener() {
            public void actionPerformed(ActionEvent arg0){
                if(ss!=59){ss++;}
                else{mm++;ss=0;}
                clock.setText("用时：  "+mm+":"+ss);
                flagNum.setText(Integer.toString(countFlag));
                lightNum.setText("剩余提示次数："+Integer.toString(countLight));
            }
        });
      // lightPicture.setcursor(Cursor.getPredefinedcursor(CursOr.HAND CURSOR));
        setLayout(new FlowLayout());//从左到右排布，1表示居中对齐
        add(clock);
        add(flagPicture);
        add(flagNum);
        add(lightPicture);
        add(lightNum);
    }
    public void hp_start(){
        
        mm=0;ss=0;countFlag=gp.flagNum;countLight=3;
        time.restart();



    }

}

//light标签的监听器
class gettrick implements ActionListener{
    public void actionPerformed(ActionEvent arg0){
        /*首先判断count是否大于零 */
        if(hp.countLight>0){
            gp.trick();
            hp.countLight--;
        }
        else{
            JOptionPane.showMessageDialog(null,"三次提示机会都用完了","啊呀",JOptionPane.PLAIN_MESSAGE);
        }    
    }
}

class bottomPanel extends JPanel{//石希子

public JButton bb;//"开始"按钮 ，点击后 计时器开始工作，button可以被点击
public JButton rb;//"重置"按钮，变成默认大小，一切按钮都还原
public JButton ud;//“自定义”按钮，用户点了这个按钮后，雷区就会变成他所输入的那么大
public JTextArea rows;//用户输入行数的地方
public JTextArea cols;//用户输入列数的地方

public bottomPanel(){
    /*添加元素，并做好布局 */
    bb=new JButton("开始/重置");
    ud=new JButton("确认修改");
    JLabel d=new JLabel("(自定义行和列)");
    rows=new JTextArea("行");
    cols=new JTextArea("列");
    bb.addActionListener(new begin());
    ud.addActionListener(new user_defined());
    rows.setBorder(BorderFactory.createBevelBorder(1));
    rows.setRows(1);
    rows.setColumns(2);
    cols.setBorder(BorderFactory.createBevelBorder(1));
    cols.setRows(1);
    cols.setColumns(2);
    add(bb);
    add(ud);
    add(rows);
    add(cols);
    add(d);
    }   

}
    /*多个button的动作监听器使用内部类的方法实现 */
        //bb 即“开始按钮的”监听器
    class begin implements ActionListener{
        public void actionPerformed(ActionEvent arg0){
                gp.gp_start();
                hp.hp_start();
            }
        }
            //ud 用户自定义雷区大小的监听器
    class user_defined implements ActionListener{
        int rs;
        int cs;
                public void actionPerformed(ActionEvent arg0){
                       try {
                     cs = Integer.parseInt(bp.rows.getText());
                     rs = Integer.parseInt(bp.cols.getText());
                       } catch (Exception e) {
                        // TODO: handle exception
                        JOptionPane.showMessageDialog(null,"请输入两个正整数！！！","！",JOptionPane.PLAIN_MESSAGE);
                       }

                       if(rs>0&&cs>0){gp.cols=cs;gp.rows=rs;JOptionPane.showMessageDialog(null,"修改成功，请点击开始按钮"," ",JOptionPane.PLAIN_MESSAGE);}
                       else{JOptionPane.showMessageDialog(null,"请不要输入0、负数！！！","！",JOptionPane.PLAIN_MESSAGE);}
            }
        }
    class Btn extends JButton{
    public int i,j;//这是用来记录位置信息的
} 
}