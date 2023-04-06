
import javax.swing.*;
import java.awt.*;
import java.awt.geom.Line2D;
import java.util.ArrayList;

public class MyClass extends JPanel {

    private final int pix = 10;      // 픽셀 1개 가로세로 크기
    private final int numX = 30;   // 제1사분면 x 좌표 범위
    private final int numY = 30;   // 제1사분면 y 좌표 범위
    private final int sizeX = numX*pix; // 모눈종이 x축 크기
    private final int sizeY = numY*pix; // 모눈종이 y축 크기
    private ArrayList<xypos> arr;
    private ArrayList<xypos> arr2;
    private ArrayList<xypos> arr3;
    private ArrayList<xypos> arr4;
    private Triangle tri;
    private panel_graph gpanel;

    MyClass() {
        setLayout(new FlowLayout());
        gpanel = new panel_graph();
        add(gpanel);
        add(new panel_control());
        arr = new ArrayList<>();
        arr2 =new ArrayList<>();
        arr3 = new ArrayList<>();
        arr4 = new ArrayList<>();
    }


    class Matrix{
        double[][] matrix= new double[3][3];
        public Matrix(){
            init();
        }

        public void init(){
            for(int i=0; i<3; i++){
                for(int j=0; j<3; j++){
                    if (i==j)
                        matrix[i][j]=1;
                    else
                        matrix[i][j]=0;
                }
            }
        }
        public void setTranslate(int tx, int ty){
            matrix[2][0]=tx;
            matrix[2][1]=ty;
        }

        public void setScale(double sx, double sy){
            matrix[0][0]*=sx;
            matrix[1][1]*=sy;
        }

        public void setRotation(int angle){
            double radian=Math.toRadians(angle);
            matrix[0][0]=Math.cos(radian);
            matrix[0][1]=Math.sin(radian);
            matrix[1][0]=-Math.sin(radian);
            matrix[1][1]=Math.cos(radian);
        }

        public xypos calcPos(xypos p){
            double[] pos=new double[3];

            pos[0]=p.getX();
            pos[1]=p.getY();
            pos[2]=p.homogen;

            pos[0]=pos[0]*matrix[0][0]+ pos[1]*matrix[1][0]+ pos[2]*matrix[2][0];
            pos[1]=pos[0]*matrix[0][1]+ pos[1]*matrix[1][1]+ pos[2]*matrix[2][1];
            pos[2]=pos[0]*matrix[0][2]+ pos[1]*matrix[1][2]+ pos[2]*matrix[2][2];

            p.x=(int)pos[0];
            p.y=(int)pos[1];
            p.homogen=(int)pos[2];

            return p;
        }

        public double[][] calcM(double[][] m){
            m[0][0]*=matrix[0][0]+matrix[1][0]+matrix[2][0];
            m[0][1]*=matrix[0][0]+matrix[1][0]+matrix[2][0];
            m[0][2]*=matrix[0][0]+matrix[1][0]+matrix[2][0];


            m[1][0]*=matrix[0][1]+matrix[1][1]+matrix[2][1];
            m[1][1]*=matrix[0][1]+matrix[1][1]+matrix[2][1];
            m[1][2]*=matrix[0][1]+matrix[1][1]+matrix[2][1];


            m[2][0]*=matrix[0][2]+matrix[1][2]+matrix[2][2];
            m[2][1]*=matrix[0][2]+matrix[1][2]+matrix[2][2];
            m[2][2]*=matrix[0][2]+matrix[1][2]+matrix[2][2];

            return m;
        }

    }


    //(x,y)좌표 점 클래스

    class Triangle{

        xypos p1, p2, p3;

        public Triangle(int x1, int y1, int x2, int y2, int x3, int y3){
            p1=new xypos(x1, y1);
            p2=new xypos(x2,y2);
            p3=new xypos(x3, y3);
        }
        public void printT(){
            System.out.println("Triangle");
            p1.printP();
            p2.printP();
            p3.printP();
            System.out.println("end");
        }

        @Override
        public void finalize(){
            p1=null;
            p2=null;
            p3=null;
        }
    }
    class xypos{
        int x, y, homogen; // homogen은 3x3 매트릭스 연산을 위해 추가함.
        Color color;//arr 객체 내 xypos 자체에서 색상을 바꿀 수 있게 Color 객체 선언
        public xypos(int x, int y){
            this.x = x;
            this.y = y;
            this.homogen=1; //좌표에 영향 받지 않게 함.
            color=Color.BLACK;
        }

        public void setColor(Color color){
            this.color=color;
        }

        public void printP(){ //좌표를 쉽게 출력하기 위한 메소드
            System.out.println(x+", "+y);
        }

        public int getX() { return x;}

        public int getY() { return y; }

        public void setY(int y){ this.y=y; }

    }

    class panel_graph extends JPanel{
        panel_graph(){
            //모눈종이 끝 선 안잘리게 패널 크기를 모눈종이보다 조금 더 크게 한다.
            setPreferredSize(new Dimension((sizeX+1)*2, (sizeY+1)*2));
        }
        public void paintComponent(Graphics g){     // g는 GraphicsContext 객체
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D)g;
            g2.translate(sizeX,sizeY);      // 원점을 (sizeX,sizeY)로 이동.
            g2.setColor(Color.BLACK);
            //모눈종이 가로세로줄 그리기
            //좌표평면 그리기
            g2.setStroke(new BasicStroke(1));  //stroke : 도형 테두리 설정. 내부채우기설정은 setFill.
            for(int i=-sizeY; i<=sizeY; i+=pix){
                g2.drawLine(-sizeX, i, sizeX, i);
            }
            for(int i=-sizeX; i<=sizeX; i+=pix){
                g2.drawLine(i, -sizeY, i, sizeY);
            }
            // x,y축 그리기(굵은 선)
            g2.setStroke(new BasicStroke(2));
            g2.drawLine(-sizeX, 0, sizeX, 0);
            g2.drawLine(0, -sizeY, 0, sizeY);
            //그림 그리기
            for(xypos p : arr){
                g2.setColor(p.color);
                g2.fillRect(p.x*pix, -(p.y+1)*pix, pix, pix);   // 네모는 왼쪽위에서 아래로 그림
            }
            for(xypos p : arr2){
                g2.setColor(p.color);
                g2.fillRect(p.x*pix, -(p.y+1)*pix, pix, pix);   // 네모는 왼쪽위에서 아래로 그림
            }
            for(xypos p : arr3){
                g2.setColor(p.color);
                g2.fillRect(p.x*pix, -(p.y+1)*pix, pix, pix);   // 네모는 왼쪽위에서 아래로 그림
            }
        }
    }
    class panel_control extends JPanel{
        JTextField x1, y1, x2, y2, x3, y3, xc, yc, ds, xs, ys, radius, xm, ym;

        JButton btn1, btn2, btn3, btn4, btnClear, btnCompare, btnscale, btnmove, matrixscale;

        private void triangleDraw(){
            DDA_Algorithm(tri.p1.getX(), tri.p1.getY(), tri.p2.getX(), tri.p2.getY());
            DDA_Algorithm(tri.p2.getX(), tri.p2.getY(), tri.p3.getX(), tri.p3.getY());
            DDA_Algorithm(tri.p3.getX(), tri.p3.getY(), tri.p1.getX(), tri.p1.getY());
        }
        private void circleMidpoint(int xCenter, int yCenter, int r){
            int x=0;
            int y=r;
            int p=1-r;

            circlePlotPoints(xCenter, yCenter, x, y);

            while(x<y){
                x++;
                if(p<0)
                    p+=2*x+1;
                else{
                    y--;
                    p+=2*(x-y)+1;
                }
                circlePlotPoints(xCenter, yCenter, x, y);
            }
        }
        private void circleScaling(int xCenter, int yCenter, int r, double scale){
            arr3.clear();
            int x=0;
            double yt=r*scale;
            int y = (int)Math.round(yt);
            int p=1-r;

            circlePlotPoints(xCenter, yCenter, x, y);

            while(x<y){
                x++;
                if(p<0)
                    p+=2*x+1;
                else{
                    y--;
                    p+=2*(x-y)+1;
                }
                circlePlotPoints(xCenter, yCenter, x, y);
            }
        }
        private void circleMove(int xCenter, int yCenter, int r, double scale){
            arr3.clear();
            int x=0;
            double yt=r*scale;
            int y = (int)Math.round(yt);
            int p=1-r;

            circlePlotPoints(xCenter, yCenter, x, y);

            while(x<y){
                x++;
                if(p<0)
                    p+=2*x+1;
                else{
                    y--;
                    p+=2*(x-y)+1;
                }
                circlePlotPoints(xCenter, yCenter, x, y);
            }
        }
        private void circlePlotPoints(int xCenter, int yCenter, int x, int y){
            arr3.add(new xypos(xCenter+x, yCenter+y));
            arr3.add(new xypos(xCenter-x, yCenter+y));
            arr3.add(new xypos(xCenter+x, yCenter-y));
            arr3.add(new xypos(xCenter-x, yCenter-y));

            arr3.add(new xypos(xCenter+y, yCenter+x));
            arr3.add(new xypos(xCenter-y, yCenter+x));
            arr3.add(new xypos(xCenter+y, yCenter-x));
            arr3.add(new xypos(xCenter-y, yCenter-x));
        }
        private void compare(){
            int distance=arr2.get(0).getY()-arr.get(0).getY(); //높이차를 저장
            int cnt=0; //점 갯수를 잰다.

            System.out.println("Compare...");

            for(xypos pt:arr2){
                pt.setY(pt.getY()-distance);//브레센햄 알고리즘 배열에 대해 높이차를 없애는 작업을 함
                cnt++; //점 갯수를 잰다.
            }

            for(int i=0; i<cnt; i++){
                if(arr.get(i).getY()!=arr2.get(i).getY()){
                    arr2.get(i).setColor(Color.RED);
                    System.out.print("다른 점: ");
                    arr2.get(i).printP();
                }
                else if(arr.get(i).getX()!=arr2.get(i).getX()){
                    arr2.get(i).setColor(Color.RED);
                    System.out.print("다른 점: ");
                    arr2.get(i).printP();
                }
            }

            for(xypos pt:arr2){
                pt.setY(pt.getY()+distance);//브레센햄 좌표 원상복구.
            }
        }

        private void bresenham_Algorithm(int x1, int y1, int x2, int y2){
            int dx=Math.abs(x2-x1);
            int dy=Math.abs(y2-y1);
            int p=2*dy-dx;
            int twoDy=2*dy;
            int twoDyDx=2*(dy-dx);

            int p2=2*dx-dy;
            int twoDy2=2*dx;
            int twoDyDx2=2*(dx-dy);

            int x, y, xEnd, yEnd;
            double m, mm;

            if(x2>x1){
                x=x1;
                y=y1;
                xEnd=x2;
                yEnd=y2;
            }

            else {
                x = x2;
                y = y2;
                xEnd = x1;
                yEnd = y1;
            }

            m=(double)(yEnd-y)/(xEnd-x);
            mm=Math.abs(m);
            System.out.println("m="+m);

            arr2.add(arr2.size(), new xypos(x1,y1));

            if(m>=0&&m<=1){ //기울기가 양수고 1이하일 때

                while (x<xEnd){
                    x++;
                    if(p<0){
                        p+=twoDy;
                    }
                    else {
                        y++;
                        p+=twoDyDx;
                    }
                    arr2.add(arr2.size(), new xypos(x,y));
                }
            }
            else if(m>1&&Double.isInfinite(m)==false){ //기울기가 양수이고 1보다 클 때

                while(y<yEnd){
                    y++;
                    if(p<0){
                        p+=twoDy2;
                    }
                    else{
                        x++;
                        p+=twoDyDx2;
                    }
                    arr2.add(arr2.size(), new xypos(x,y));
                }
            }
            else if(m<0&&m>=-1){ //기울기가 음수이고 -1 이내일 때

                while (x<xEnd){
                    x++;
                    if(p<0){
                        p+=twoDy;
                    }
                    else {
                        y--;
                        p+=twoDyDx;
                    }
                    arr2.add(arr2.size(), new xypos(x,y));
                }
            }
            else if (m<-1&&Double.isInfinite(m)==false){ //기울기가 음수이고 -1 너머일 때
                while(y<yEnd){
                    y--;
                    if(p<0){
                        p+=twoDy2;
                    }
                    else{
                        x++;
                        p+=twoDyDx2;
                    }
                    arr2.add(arr2.size(), new xypos(x,y));
                }
            }
            else if(m<0) {
                while (x < xEnd) {
                    y--;
                    arr2.add(arr2.size(), new xypos(x, y));
                }
            }
            else{
                while (y < yEnd) {
                    y++;
                    arr2.add(arr2.size(), new xypos(x, y));
                }
            }

            for(xypos pt:arr2){
                pt.printP();
            }
        }
        private void DDA_Algorithm(int x1, int y1, int x2, int y2){
            float m;
            float procalm;

            if(x1>x2){ //x축의 방향이 반대일 시 뒤집는 연산을 메소드 안으로 가져옴.
                int tmpX=x1;
                x1=x2;
                x2=tmpX;

                int tmpY=y1;
                y1=y2;
                y2=tmpY;
            }


            m = (float)(y2-y1)/(float)(x2-x1);
            procalm = (float)(x2-x1)/(float)(y2-y1);
            System.out.println(m);
            System.out.println(procalm);
            int dx = x1;
            int dy = y1;
            int dxx = x2;
            int dyy = y2;
            int temp1 = y1;
            int temp2 = x1;
            int temp3 = x2;
            float rem = 0;

            if(m > 0 && m <= 1) { //기울기가 0부터 1사이일 경우 + 1일 경우
                for (int i = x1; i < x2; i++) {
                    arr.add(arr.size(), new xypos(dx, dy));//arraylist에 추가
                    dx += 1;
                    rem += m;
                    dy = (int) Math.round(rem + temp1);
                }
                arr.add(arr.size(), new xypos(x2, y2));
            }
            else if(m > 1 && x1 != x2){ //기울기가 1보다 크고 |이 아닐때
                for(int i = y1; i < y2; i++){
                    arr.add(arr.size(), new xypos(dx, dy));
                    dy += 1;
                    rem += procalm;
                    dx = (int)Math.round(rem+temp2);
                }
                arr.add(arr.size(), new xypos(x2,y2));
            }
            else if(m >=-1 && m < 0){ //기울기가 -1보다 같거나 크고 0보다 작을 때
                for(int i = x1; i < x2; i++){
                    arr.add(arr.size(), new xypos(dx, dy));
                    dx += 1;
                    rem += m;
                    dy = (int)Math.round(rem+temp1);
                }
                arr.add(arr.size(), new xypos(x2,y2));
            }
            else if(m < -1){ //기울기가 -1보다 작고 |이 아닐때
                for(int i = y2; i < y1; i++){
                    arr.add(arr.size(), new xypos(dxx, dyy));
                    dyy += 1;
                    rem += procalm;
                    dxx = (int)Math.round(rem+temp3);
                }
                arr.add(arr.size(), new xypos(x1,y1));
            }
            else if (Double.isInfinite(procalm)){
                for(int i=x1; i<x2; i++){
                    arr.add(arr.size(), new xypos(dx, dy));
                    dx+=1;
                }
                arr.add(arr.size(), new xypos(x1,y1));
            }

            for(xypos pt:arr){
                pt.printP();
            }
        }
        panel_control(){
            setPreferredSize(new Dimension(300, 150));

            x1 = new JTextField();  //좌표값 입력 텍스트필드
            y1 = new JTextField();
            x2 = new JTextField();
            y2 = new JTextField();
            x3 = new JTextField();
            y3 = new JTextField();
            xc = new JTextField();
            yc = new JTextField();
            ds = new JTextField("1");
            xs = new JTextField("1");
            ys = new JTextField("1");
            xm = new JTextField();
            ym = new JTextField();
            radius = new JTextField();
            btn1 = new JButton("DDA");
            btn2 = new JButton("Bres");
            btn3 = new JButton("Circ");
            btn4 = new JButton("Triangle");
            btnClear = new JButton("Clear");
            btnCompare=new JButton("Compare");
            btnscale=new JButton("scale");
            btnmove = new JButton("Move");
            matrixscale = new JButton("MScale");

            setLayout(new GridLayout(0, 4, 1, 1));    // 격자 형태 레이아웃
            add(new JLabel("    X1   Y1"));
            add(x1);
            add(y1);
            add(btn1);
            add(new JLabel("    X2   Y2"));
            add(x2);
            add(y2);
            add(btn2);
            add(new JLabel("    X3   Y3"));
            add(x3);
            add(y3);
            add(btnCompare);
            add(new JLabel("           "));
            add(new JLabel("           "));
            add(new JLabel("           "));
            add(btn4);
            add(new JLabel("    Xc    Yc"));
            add(xc);
            add(yc);
            add(btn3);
            add(new JLabel("           "));
            add(new JLabel("    RADIUS  "));
            add(radius);

            add(btn3);
            add(new JLabel("           "));
            add(new JLabel("    SCALE  "));
            add(ds);

            add(btnscale);
            add(new JLabel("           "));
            add(new JLabel("     move  "));
            add(xm);
            add(ym);
            add(btnmove);
            add(btnClear);

            add(xs);
            add(ys);
            add(matrixscale);



            btn1.addActionListener(e -> {
                // 입력값 받아오기
                int x = Integer.parseInt(x1.getText());
                int xx = Integer.parseInt(x2.getText());
                int y = Integer.parseInt(y1.getText());
                int yy = Integer.parseInt(y2.getText());

                //DDA알고리즘 호출
                DDA_Algorithm(x,y,xx,yy);
                gpanel.repaint();
                //arr.clear();    //좌표리스트 초기화
            });

            btn2.addActionListener(e->{

                int x = Integer.parseInt(x1.getText());
                int xx = Integer.parseInt(x2.getText());
                int y = Integer.parseInt(y1.getText());
                int yy = Integer.parseInt(y2.getText());
/*
                if(x>xx){
                    int tmpY=y;
                    y=yy;
                    yy=tmpY;
                }
*/
                bresenham_Algorithm(x, y, xx, yy);
                //브레센햄 알고리즘 집어넣기
                gpanel.repaint();
            });

            btn3.addActionListener(e->{

                int x=Integer.parseInt(xc.getText());
                int y=Integer.parseInt(yc.getText());
                int r=Integer.parseInt(radius.getText());

                circleMidpoint(x, y, r);
                gpanel.repaint();
            });

            btn4.addActionListener(e->{ //삼각형 그리는 알고리즘
                int x = Integer.parseInt(x1.getText());
                int xx = Integer.parseInt(x2.getText());
                int xxx = Integer.parseInt(x3.getText());
                int y = Integer.parseInt(y1.getText());
                int yy = Integer.parseInt(y2.getText());
                int yyy = Integer.parseInt(y3.getText());

                tri=new Triangle(x, y, xx, yy, xxx, yyy);
                triangleDraw();
                gpanel.repaint();
            });

            btnClear.addActionListener(e -> {
                arr.clear();    //좌표리스트 초기화
                arr2.clear();
                arr3.clear();
                tri.finalize();
                gpanel.repaint();
            });

            btnCompare.addActionListener(e->{
                compare();
                gpanel.repaint();
            });
            btnscale.addActionListener(e->{

                int x=Integer.parseInt(xc.getText());
                int y=Integer.parseInt(yc.getText());
                int r=Integer.parseInt(radius.getText());
                double s = Double.parseDouble(ds.getText());

                circleScaling(x, y, r, s);
                gpanel.repaint();
            });
            btnmove.addActionListener(e->{
                /*
                arr3.clear();
                int x=Integer.parseInt(xc.getText())+Integer.parseInt(xm.getText());
                xc.setText(x+"");
                xm.setText("");
                int y=Integer.parseInt(yc.getText())+Integer.parseInt(ym.getText());
                yc.setText(y+"");
                ym.setText("");
                int r=Integer.parseInt(radius.getText());
                double s = Double.parseDouble(ds.getText());
                circleMove(x, y, r, s);
                */



                arr.clear();
                Matrix m=new Matrix();


                int x=Integer.parseInt(xm.getText());
                int y=Integer.parseInt(ym.getText());

                m.setTranslate(x, y);

                tri.p1=m.calcPos(tri.p1);
                tri.p2=m.calcPos(tri.p2);
                tri.p3=m.calcPos(tri.p3);

                triangleDraw();

                gpanel.repaint();
            });
            btnmove.addActionListener(e->{
                /*
                arr3.clear();
                int x=Integer.parseInt(xc.getText())+Integer.parseInt(xm.getText());
                xc.setText(x+"");
                xm.setText("");
                int y=Integer.parseInt(yc.getText())+Integer.parseInt(ym.getText());
                yc.setText(y+"");
                ym.setText("");
                int r=Integer.parseInt(radius.getText());
                double s = Double.parseDouble(ds.getText());
                circleMove(x, y, r, s);
                */



                arr.clear();
                Matrix m=new Matrix();


                int x=Integer.parseInt(xm.getText());
                int y=Integer.parseInt(ym.getText());

                m.setTranslate(x, y);

                tri.p1=m.calcPos(tri.p1);
                tri.p2=m.calcPos(tri.p2);
                tri.p3=m.calcPos(tri.p3);

                triangleDraw();

                gpanel.repaint();
            });
            matrixscale.addActionListener(e->{

                arr.clear();
                Matrix m=new Matrix();

                double x=Double.parseDouble(xs.getText());
                double y=Double.parseDouble(ys.getText());

                m.setScale(x, y);

                tri.p1=m.calcPos(tri.p1);
                tri.p2=m.calcPos(tri.p2);
                tri.p3=m.calcPos(tri.p3);

                triangleDraw();

                gpanel.repaint();
            });
        }
    }
}