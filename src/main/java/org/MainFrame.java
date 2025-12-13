package org;

import javafx.scene.text.Font;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame{

    private final InputPanel.FootPanel pnl1;
    private final InputPanel.PatchPanel pnl2;
    private final Calculator calculator;

    private double defaultFontSize;

    public MainFrame() {

        Font defaultFont = Font.getDefault();

        if (defaultFont != null) {
            double size = defaultFont.getSize();
            defaultFontSize = size * 1.3;
        }

        calculator = new Calculator();
        pnl1 = new InputPanel.FootPanel(this);
        pnl2 =  new InputPanel.PatchPanel(this);
        setContentPane(pnl2);
        this.pack();
        Dimension dim2 = this.getSize();
        setContentPane(pnl1);
        this.pack();
        Dimension dim1 = this.getSize();
        Dimension min = new Dimension(Integer.max(dim1.width, dim2.width), Integer.max(dim1.height, dim2.height));

        this.setMinimumSize( min );
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
    }

    public void setFootMeasures(double a, double b, double c, double d){
        calculator.setFootMeasures(a, b, c, d);
    }
    public void setPatchMeasures(double a, double b){
        calculator.setPatchMeasures(a, b);
    }
    public void setPatchCounts(int a, int b){
        calculator.setPatchCounts(a, b);
    }
    public void setStretchiness(double a){
        calculator.setStretchiness(a);
    }

    public void showNextPanel(){
        if (getContentPane().equals(pnl1)){
            setContentPane(pnl2);

            this.revalidate();
            this.repaint();

        }
        else{
            InstructionPanel inst = null;
            if (getContentPane().equals(pnl2)) {
                inst = new InstructionPanel.StartSock(this, calculator.getSockStartMeasures());
            }
            else if (getContentPane().getClass().equals(InstructionPanel.StartSock.class)) {
                inst = new InstructionPanel.SockHeel(this, calculator.getHeelMeasures());
            }
            else if (getContentPane().getClass().equals(InstructionPanel.SockHeel.class)) {
                inst = new InstructionPanel.HeelTriangles(this, calculator.getTriangleMeasures());
            }
            else if (getContentPane().getClass().equals(InstructionPanel.HeelTriangles.class)) {
                inst = new InstructionPanel.SockBody(this, calculator.getContractionList(), calculator.getHeelMid(), calculator.getFinalRoundStitchesBeforeToe());
            }
            else if (getContentPane().getClass().equals(InstructionPanel.SockBody.class)) {
                inst = new InstructionPanel.Toes(this, calculator.getToeShapeData());
            }

            if (inst != null) {
                setContentPane(inst);
                inst.requestFocus();
                this.revalidate();
                this.repaint();
            }
        }
    }

    public void showPreviousPanel(){
        if (getContentPane().equals(pnl2)){
            setContentPane(pnl1);
            this.revalidate();
            this.repaint();

        }
        else if (getContentPane().getClass().equals(InstructionPanel.StartSock.class)) {
            setContentPane(pnl2);
            this.revalidate();
            this.repaint();
        }
        else if (getContentPane().equals(pnl1)){

        }
        else {
            InstructionPanel inst = null;
            if (getContentPane().getClass().equals(InstructionPanel.SockHeel.class)) {
                inst = new InstructionPanel.StartSock(this, calculator.getSockStartMeasures());
            }
            else if (getContentPane().getClass().equals(InstructionPanel.HeelTriangles.class)) {
                inst = new InstructionPanel.SockHeel(this, calculator.getHeelMeasures());
            }
            else if (getContentPane().getClass().equals(InstructionPanel.SockBody.class)) {
                inst = new InstructionPanel.HeelTriangles(this, calculator.getTriangleMeasures());
            }
            else if (getContentPane().getClass().equals(InstructionPanel.Toes.class)) {
                inst = new InstructionPanel.SockBody(this, calculator.getContractionList(), calculator.getHeelMid(), calculator.getFinalRoundStitchesBeforeToe());
            }

            if (inst != null) {
                setContentPane(inst);
                inst.requestFocus();
                this.revalidate();
                this.repaint();
            }
        }
    }

    public static void main(String[] args) {

        try {
            //UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());  // Windows Look and feel
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (ClassNotFoundException | InstantiationException | IllegalAccessException | UnsupportedLookAndFeelException e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                JFrame frame = new MainFrame();
                frame.setVisible(true);
                System.out.println("final dim: " + frame.getSize());
            }
        });
    }

    public double getFontSize(){
        return defaultFontSize;
    }

}
