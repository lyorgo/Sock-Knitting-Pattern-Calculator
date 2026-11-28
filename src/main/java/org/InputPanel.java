package org;

import org.apache.batik.anim.dom.SVGOMTextElement;
import org.apache.batik.swing.JSVGCanvas;
import org.w3c.dom.Element;
import org.w3c.dom.svg.SVGDocument;
import org.w3c.dom.svg.SVGLength;
import org.w3c.dom.svg.SVGSVGElement;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.plaf.FontUIResource;
import javax.swing.text.StyleContext;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Locale;

import static org.Util.*;

public abstract class InputPanel extends JPanel {

    private final MainFrame mainFrame;
    private JPanel contentPane;
    private JPanel textFieldsPanel;
    private JPanel rightPanel;
    private JPanel leftPanel;
    private JPanel navPanel;
    private JTextField aNum;
    private JTextField bNum;
    private JTextField cNum;
    private JTextField dNum;
    private JLabel aNumLbl;
    private JLabel bNumLbl;
    private JLabel cNumLbl;
    private JLabel dNumLbl;
    private JLabel titleLabel;
    private JButton nextButton;
    private JButton backButton;
    private JLabel aNumUnit;
    private JLabel bNumUnit;
    private JLabel cNumUnit;
    private JLabel dNumUnit;
    private JLabel noteLabel;
    private JTextField eNum;
    private JLabel eNumLbl;
    private JLabel eNumUnit;

    private static final Color txtErrorColor = new Color(245, 125, 140, 255);
    private static final Color txtOkColor = new Color(255, 255, 255, 255);

    private static final String parent = "parent";
    private static final String nameInSvg = "nameInSvg";
    private static final String dataType = "dataType";


    private SVGDocument svgDoc;


    public InputPanel(String filename, MainFrame parentFrame, String a_type, String b_type, String c_type, String d_type, String e_type) {
        mainFrame = parentFrame;
        this.setLayout(new BorderLayout());
        this.add(contentPane, BorderLayout.CENTER);

        aNum.getDocument().putProperty(parent, aNum);
        bNum.getDocument().putProperty(parent, bNum);
        cNum.getDocument().putProperty(parent, cNum);
        dNum.getDocument().putProperty(parent, dNum);
        eNum.getDocument().putProperty(parent, eNum);
        aNum.getDocument().putProperty(nameInSvg, "ID_a_num");
        bNum.getDocument().putProperty(nameInSvg, "ID_b_num");
        cNum.getDocument().putProperty(nameInSvg, "ID_c_num");
        dNum.getDocument().putProperty(nameInSvg, "ID_d_num");
        aNum.getDocument().putProperty(dataType, a_type);
        bNum.getDocument().putProperty(dataType, b_type);
        cNum.getDocument().putProperty(dataType, c_type);
        dNum.getDocument().putProperty(dataType, d_type);
        eNum.getDocument().putProperty(dataType, e_type);

        nextButton.addActionListener(new BtnNextListener());
        backButton.addActionListener(new BtnPrevListener());

        double textSize = mainFrame.getFontSize();

        if (textSize != 0) {
            updateFont(aNum, textSize);
            updateFont(bNum, textSize);
            updateFont(cNum, textSize);
            updateFont(dNum, textSize);
            updateFont(eNum, textSize);
            updateFont(aNumLbl, textSize);
            updateFont(bNumLbl, textSize);
            updateFont(cNumLbl, textSize);
            updateFont(dNumLbl, textSize);
            updateFont(eNumLbl, textSize);
            updateFont(aNumUnit, textSize);
            updateFont(bNumUnit, textSize);
            updateFont(cNumUnit, textSize);
            updateFont(dNumUnit, textSize);
            updateFont(eNumUnit, textSize);
            updateFont(titleLabel, textSize * 1.2);
            updateFont(nextButton, textSize);
            updateFont(backButton, textSize);

            int pad1 = (int) Math.round(textSize * 1.5);
            int pad2 = (int) Math.round(textSize * 0.3);
            contentPane.setBorder(new EmptyBorder(pad1, pad1, pad1, pad1));
            textFieldsPanel.setBorder(new EmptyBorder(pad2, pad2, pad2, pad2));

            try {
                SVGMetaPost converter = new SVGMetaPost(filename);
                svgDoc = (SVGDocument) converter.getSVGDocument();

                Element a_number = svgDoc.getElementById("ID_a_num");
                Element b_number = svgDoc.getElementById("ID_b_num");
                Element c_number = svgDoc.getElementById("ID_c_num");
                Element d_number = svgDoc.getElementById("ID_d_num");

                a_number.setTextContent("");
                b_number.setTextContent("");
                c_number.setTextContent("");
                d_number.setTextContent("");

                ArrayList<Double> data = loadData();
                if (data != null && data.size() >= 5) {
                    setData(data.get(0), aNum, a_number);
                    setData(data.get(1), bNum, b_number);
                    setData(data.get(2), cNum, c_number);
                    setData(data.get(3), dNum, d_number);
                    eNum.setText(data.get(4).toString().replaceAll("\\.", ","));
                }

                JSVGCanvas canvas = new JSVGCanvas();
                rightPanel.add(canvas, BorderLayout.CENTER);
                canvas.setBackground(transparent);
                final SVGSVGElement rootElement = svgDoc.getRootElement();
                final SVGLength width = rootElement.getWidth().getBaseVal();
                final SVGLength height = rootElement.getHeight().getBaseVal();
                int imageHeight = 280;
                int imageWidth = (int) Math.ceil(width.getValue() * imageHeight / height.getValue());

                rightPanel.setMinimumSize(new Dimension(imageWidth, imageHeight));
                canvas.setSVGDocument(svgDoc);

            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        aNum.getDocument().addDocumentListener(new TextChangeListener());
        bNum.getDocument().addDocumentListener(new TextChangeListener());
        cNum.getDocument().addDocumentListener(new TextChangeListener());
        dNum.getDocument().addDocumentListener(new TextChangeListener());
    }

    public void setTitleLbl(String a) {
        titleLabel.setText(a);
    }

    public void setNoteLbl(String a) {
        noteLabel.setText(a);
    }

    /**
     * Set the labels before TextFields
     */
    public void setLabels(String a, String b, String c, String d, String e) {
        aNumLbl.setText(a);
        bNumLbl.setText(b);
        cNumLbl.setText(c);
        dNumLbl.setText(d);
        eNumLbl.setText(e);
    }

    /**
     * Set the unit tets after the TextFields
     */
    public void setUnits(String a, String b, String c, String d, String e) {
        aNumUnit.setText(a);
        bNumUnit.setText(b);
        cNumUnit.setText(c);
        dNumUnit.setText(d);
        eNumUnit.setText(e);
    }

    public void hideLastTextField() {
        eNum.setVisible(false);
        eNumLbl.setVisible(false);
        eNumUnit.setVisible(false);
        eNum.setText("0");
    }

    public void hideBackButton() {
        backButton.setVisible(false);
    }

    public void setToolTipText(String a, String b, String c, String d, String e) {
        if (a != null && !a.isEmpty()) aNum.setToolTipText(a);
        if (b != null && !b.isEmpty()) bNum.setToolTipText(b);
        if (c != null && !c.isEmpty()) cNum.setToolTipText(c);
        if (d != null && !d.isEmpty()) dNum.setToolTipText(d);
        if (e != null && !e.isEmpty()) eNum.setToolTipText(e);
    }

    /**
     * Set the TextFields and svg element values
     *
     * @param data     - the new data to be set to
     * @param num      - JTextField element whose value to change
     * @param x_number - svg element whose value to change
     */
    private void setData(double data, JTextField num, Element x_number) {
        String type = num.getDocument().getProperty(dataType).toString();
        if (type.equals(strInt)) {
            int d = (int) data;
            num.setText(String.valueOf(d));
            x_number.setTextContent("= " + d);
        } else if (type.equals(strDouble)) {
            num.setText(String.valueOf(data).replaceAll("\\.", ","));
            x_number.setTextContent("= " + String.valueOf(data).replaceAll("\\.", ","));
        }
    }

    {
// GUI initializer generated by IntelliJ IDEA GUI Designer
// >>> IMPORTANT!! <<<
// DO NOT EDIT OR ADD ANY CODE HERE!
        $$$setupUI$$$();
    }

    /**
     * Method generated by IntelliJ IDEA GUI Designer
     * >>> IMPORTANT!! <<<
     * DO NOT edit this method OR call it in your code!
     *
     * @noinspection ALL
     */
    private void $$$setupUI$$$() {
        contentPane = new JPanel();
        contentPane.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(1, 3, new Insets(0, 0, 0, 0), 50, -1));
        Font contentPaneFont = this.$$$getFont$$$(null, -1, 20, contentPane.getFont());
        if (contentPaneFont != null) contentPane.setFont(contentPaneFont);
        leftPanel = new JPanel();
        leftPanel.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(4, 1, new Insets(0, 0, 0, 0), -1, -1));
        contentPane.add(leftPanel, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_BOTH, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        navPanel = new JPanel();
        navPanel.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(1, 2, new Insets(0, 0, 0, 0), -1, -1));
        leftPanel.add(navPanel, new com.intellij.uiDesigner.core.GridConstraints(3, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_SOUTH, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        final JPanel panel1 = new JPanel();
        panel1.setLayout(new BorderLayout(0, 0));
        navPanel.add(panel1, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_BOTH, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        backButton = new JButton();
        backButton.setText("Back");
        panel1.add(backButton, BorderLayout.CENTER);
        final JPanel panel2 = new JPanel();
        panel2.setLayout(new BorderLayout(0, 0));
        navPanel.add(panel2, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_BOTH, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        nextButton = new JButton();
        nextButton.setText("Next");
        panel2.add(nextButton, BorderLayout.CENTER);
        textFieldsPanel = new JPanel();
        textFieldsPanel.setLayout(new com.intellij.uiDesigner.core.GridLayoutManager(5, 3, new Insets(0, 0, 0, 0), 10, 10));
        textFieldsPanel.setAlignmentX(0.5f);
        textFieldsPanel.setAlignmentY(0.5f);
        textFieldsPanel.setMinimumSize(new Dimension(300, 172));
        leftPanel.add(textFieldsPanel, new com.intellij.uiDesigner.core.GridConstraints(2, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 2, false));
        aNum = new JTextField();
        textFieldsPanel.add(aNum, new com.intellij.uiDesigner.core.GridConstraints(0, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(80, -1), null, 0, false));
        bNum = new JTextField();
        textFieldsPanel.add(bNum, new com.intellij.uiDesigner.core.GridConstraints(1, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(80, -1), null, 0, false));
        cNum = new JTextField();
        cNum.setText("");
        textFieldsPanel.add(cNum, new com.intellij.uiDesigner.core.GridConstraints(2, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(80, -1), null, 0, false));
        dNum = new JTextField();
        textFieldsPanel.add(dNum, new com.intellij.uiDesigner.core.GridConstraints(3, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(80, -1), null, 0, false));
        bNumLbl = new JLabel();
        bNumLbl.setText("Circumference b");
        textFieldsPanel.add(bNumLbl, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cNumLbl = new JLabel();
        cNumLbl.setText("Length c");
        textFieldsPanel.add(cNumLbl, new com.intellij.uiDesigner.core.GridConstraints(2, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        dNumLbl = new JLabel();
        dNumLbl.setText("Length d");
        textFieldsPanel.add(dNumLbl, new com.intellij.uiDesigner.core.GridConstraints(3, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        aNumUnit = new JLabel();
        aNumUnit.setText("cm");
        textFieldsPanel.add(aNumUnit, new com.intellij.uiDesigner.core.GridConstraints(0, 2, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        bNumUnit = new JLabel();
        bNumUnit.setText("cm");
        textFieldsPanel.add(bNumUnit, new com.intellij.uiDesigner.core.GridConstraints(1, 2, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        cNumUnit = new JLabel();
        cNumUnit.setText("cm");
        textFieldsPanel.add(cNumUnit, new com.intellij.uiDesigner.core.GridConstraints(2, 2, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        dNumUnit = new JLabel();
        dNumUnit.setText("cm");
        textFieldsPanel.add(dNumUnit, new com.intellij.uiDesigner.core.GridConstraints(3, 2, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        aNumLbl = new JLabel();
        aNumLbl.setText("Circumference a");
        textFieldsPanel.add(aNumLbl, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        eNumLbl = new JLabel();
        eNumLbl.setText("Label");
        textFieldsPanel.add(eNumLbl, new com.intellij.uiDesigner.core.GridConstraints(4, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        eNum = new JTextField();
        textFieldsPanel.add(eNum, new com.intellij.uiDesigner.core.GridConstraints(4, 1, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_HORIZONTAL, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_WANT_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, new Dimension(150, -1), null, 0, false));
        eNumUnit = new JLabel();
        eNumUnit.setText("Label");
        textFieldsPanel.add(eNumUnit, new com.intellij.uiDesigner.core.GridConstraints(4, 2, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        titleLabel = new JLabel();
        titleLabel.setText("Foot Measurements:");
        leftPanel.add(titleLabel, new com.intellij.uiDesigner.core.GridConstraints(0, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        noteLabel = new JLabel();
        noteLabel.setText("");
        leftPanel.add(noteLabel, new com.intellij.uiDesigner.core.GridConstraints(1, 0, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_WEST, com.intellij.uiDesigner.core.GridConstraints.FILL_NONE, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_FIXED, null, null, null, 0, false));
        rightPanel = new JPanel();
        rightPanel.setLayout(new BorderLayout(0, 0));
        Font rightPanelFont = this.$$$getFont$$$(null, -1, 20, rightPanel.getFont());
        if (rightPanelFont != null) rightPanel.setFont(rightPanelFont);
        contentPane.add(rightPanel, new com.intellij.uiDesigner.core.GridConstraints(0, 2, 1, 1, com.intellij.uiDesigner.core.GridConstraints.ANCHOR_CENTER, com.intellij.uiDesigner.core.GridConstraints.FILL_BOTH, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_SHRINK | com.intellij.uiDesigner.core.GridConstraints.SIZEPOLICY_CAN_GROW, null, null, null, 0, false));
        bNumLbl.setLabelFor(bNum);
        cNumLbl.setLabelFor(cNum);
        dNumLbl.setLabelFor(dNum);
        aNumLbl.setLabelFor(aNum);
    }

    /**
     * @noinspection ALL
     */
    private Font $$$getFont$$$(String fontName, int style, int size, Font currentFont) {
        if (currentFont == null) return null;
        String resultName;
        if (fontName == null) {
            resultName = currentFont.getName();
        } else {
            Font testFont = new Font(fontName, Font.PLAIN, 10);
            if (testFont.canDisplay('a') && testFont.canDisplay('1')) {
                resultName = fontName;
            } else {
                resultName = currentFont.getName();
            }
        }
        Font font = new Font(resultName, style >= 0 ? style : currentFont.getStyle(), size >= 0 ? size : currentFont.getSize());
        boolean isMac = System.getProperty("os.name", "").toLowerCase(Locale.ENGLISH).startsWith("mac");
        Font fontWithFallback = isMac ? new Font(font.getFamily(), font.getStyle(), font.getSize()) : new StyleContext().getFont(font.getFamily(), font.getStyle(), font.getSize());
        return fontWithFallback instanceof FontUIResource ? fontWithFallback : new FontUIResource(fontWithFallback);
    }

    /**
     * @noinspection ALL
     */
    public JComponent $$$getRootComponent$$$() {
        return contentPane;
    }


    private class BtnNextListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evt) {
            ArrayList<Boolean> errored = new ArrayList<>();
            errored.add(validateNumField(aNum));
            errored.add(validateNumField(bNum));
            errored.add(validateNumField(cNum));
            errored.add(validateNumField(dNum));
            errored.add(validateNumField(eNum));

            errored.add(validateFootPanel());
            errored.add(validatePatchPanel());

            if (errored.contains(true)) {
                textFieldsPanel.repaint();
            } else {
                double[] data = readAllData();
                sendData(data);
                saveData(data);
                mainFrame.showNextPanel();
            }
        }
    }

    private class BtnPrevListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evt) {
            mainFrame.showPreviousPanel();
        }
    }

    /**
     * Send input data to MainFrame to be used in other panels
     */
    private void sendData(double[] data) {
        if (this.getClass().equals(FootPanel.class)) {
            //double[] data = readAllData();
            mainFrame.setFootMeasures(data[0], data[1], data[2], data[3]);
        } else if (this.getClass().equals(PatchPanel.class)) {
            //double[] data = readAllData();
            mainFrame.setPatchMeasures(data[0], data[2]);
            mainFrame.setPatchCounts((int) data[1], (int) data[3]);
            mainFrame.setStretchiness(data[4]);
        }
    }

    /**
     * save input data to file
     */
    private void saveData(double[] data) {
        PrintWriter writer = null;
        try {
            String filename = "";
            if (this.getClass().equals(FootPanel.class)) {
                filename = "footData.txt";
            } else if (this.getClass().equals(PatchPanel.class)) {
                filename = "patchData.txt";
            }
            writer = new PrintWriter(filename, StandardCharsets.UTF_8);
            for (double d : data) writer.println(d);
            writer.close();
        } catch (IOException e) {
            throw new RuntimeException(e);
        } finally {
            if (writer != null) {
                writer.close();
            }
        }
    }

    /**
     * load input data from saved file
     */
    private ArrayList<Double> loadData() {
        BufferedReader reader;
        String filename = "";
        try {
            if (this.getClass().equals(FootPanel.class)) {
                filename = "footData.txt";
            } else if (this.getClass().equals(PatchPanel.class)) {
                filename = "patchData.txt";
            }
            ArrayList<Double> data = new ArrayList<>();

            reader = new BufferedReader(new FileReader(filename));
            String line;
            while ((line = reader.readLine()) != null) {
                data.add(Double.parseDouble(line));
            }
            reader.close();
            return data;
        } catch (IOException e) {
            System.out.println(filename + " does not exist (yet).");
        }
        return null;
    }

    private double[] readAllData() {
        return new double[]{readData(aNum), readData(bNum), readData(cNum), readData(dNum), readData(eNum)};
    }

    /**
     * read the value in the given TextFields
     */
    private static double readData(JTextField a) {
        String type = (String) a.getDocument().getProperty(dataType);

        double d = -1;
        try {
            if (type.equals(strDouble)) {
                d = parseDouble(a.getText());
            }
            if (type.equals(strInt)) {
                d = parseInt(a.getText());
            }
        } catch (NumberFormatException ignored) {
        }
        return d;
    }

    /**
     * checks the validity and changes the color of the given TextFields
     */
    boolean validateNumField(JTextField numField) {
        double d = readData(numField);
        if (d < 0) {
            numField.setBackground(txtErrorColor);
            return true;
        }
        if (d == 0 && !numField.equals(eNum)) { //eNum is the only TextFields that can be 0
            numField.setBackground(txtErrorColor);
            return true;
        }
        if (this.getClass().equals(FootPanel.class) && !numField.equals(eNum)) {
            if ((d < 1) || (d > 600)) { //6 m should be enough for any sock measure
                numField.setBackground(txtErrorColor);
                return true;
            }
        }
        if (this.getClass().equals(PatchPanel.class) && !numField.equals(eNum)) {
            if (numField.getDocument().getProperty(dataType).equals(strDouble) && ((d <= 2) || (d > 100))) { // test patch should be about 10 cm
                numField.setBackground(txtErrorColor);
                return true;
            }
            if (numField.getDocument().getProperty(dataType).equals(strInt) && (d <= 5)) { // test patch should be about 10
                numField.setBackground(txtErrorColor);
                return true;
            }
        }


        numField.setBackground(txtOkColor);
        if (numField.getDocument().getProperty(nameInSvg) != null) {
            System.out.println(numField.getDocument().getProperty(nameInSvg).toString() + ": " + d);
        } else {
            System.out.println("e: " + d);
        }
        return false;

    }

    /**
     * validates the input value relations in PatchPanel and opens a dialogue with an error message when the relations are unsuitable
     */
    private boolean validatePatchPanel() {
        if (!this.getClass().equals(PatchPanel.class)) return false;
        double a = readData(aNum);
        double b = readData(bNum);
        double c = readData(cNum);
        double d = readData(dNum);

        if ((d / c > 20) || (b / a > 20)) { //more than 20 stitches per cm is too fine to do by hand
            showErrorDialogue("Maximum density is 20 stitches per cm");
            return true;
        }
        double ratio = d * a / (c * b);
        if (ratio > 1) {
            showErrorDialogue("One stitches height can be at most its width");
            return true;
        }
        return false;
    }

    /**
     * validates the input value relations in FootPanel and opens a dialogue with an error message when the relations are unsuitable
     */
    private boolean validateFootPanel() {
        if (!this.getClass().equals(FootPanel.class)) return false;

        if (Calculator.validateFootMeasures(readData(aNum), readData(bNum), readData(cNum), readData(dNum))) {
            showErrorDialogue("Pattern not suitable for the given measurements");
            return true;
        }
        return false;
    }

    private void showErrorDialogue(String errorMsg) {
        JDialog dialog = new JDialog(mainFrame, "Error");
        dialog.setLayout(new BorderLayout());
        double font = mainFrame.getFontSize();
        JLabel error = new JLabel(errorMsg);
        int padding = (int) Math.round(font / 2);
        error.setBorder(new EmptyBorder(padding, padding, padding, padding));
        updateFont(error, font);
        dialog.add(error, BorderLayout.CENTER);
        dialog.pack();
        Dimension dim = dialog.getSize();
        dialog.setMinimumSize(dim);
        dialog.setLocationRelativeTo(nextButton);
        dialog.setVisible(true);
    }


    private class TextChangeListener implements DocumentListener {
        void update(DocumentEvent e) {
            JTextField textField = (JTextField) e.getDocument().getProperty(parent);
            String name = (String) e.getDocument().getProperty(nameInSvg);
            String type = (String) e.getDocument().getProperty(dataType);
            updateImage(name, textField, type);
        }

        @Override
        public void insertUpdate(DocumentEvent e) {
            //System.out.println("insertUpdate");
            update(e);
        }

        @Override
        public void removeUpdate(DocumentEvent e) {
            //System.out.println("removeUpdate");
            update(e);
        }

        @Override
        public void changedUpdate(DocumentEvent e) {
            //System.out.println("changedUpdate");
            update(e);
        }
    }


    /**
     * Updates the svg element by the ID elementID to the value of JTextField numField
     *
     * @param type either "double" or "int", depending on the data type
     */
    //public SVGContext clone1 = null;
    //StyleMap clone2 = null;
    private void updateImage(String elementID, JTextField numField, String type) {

        String newVal = "";
        try {
            if (type.equals(strDouble)) {
                double val = parseDouble(numField.getText());
                newVal = "= " + String.format("%.1f", val) + " " + strCm;
            }
            if (type.equals(strInt)) {
                int val = Integer.parseInt(numField.getText());
                newVal = "= " + val + " " + strStitches;
            }
        } catch (NumberFormatException ignored) {
        }
        Element a_number = svgDoc.getElementById(elementID);
        if (a_number == null) return;
        if (a_number.getTextContent().equals(newVal)) {
            return;
        }

        SVGOMTextElement num = (SVGOMTextElement) a_number;

        if (num.getComputedStyleMap((String) null) == null || num.getComputedStyleMap((String) null).getValue(12) == null) {
            //num.setComputedStyleMap((String) null, clone2);
            //System.out.println("num.getComputedStyleMap((String) null): " + num.getComputedStyleMap((String) null).getValue(12));
            System.out.println("Batik error");
        }
        //else {
        //    clone2 =  num.getComputedStyleMap((String) null);
        //}
        //if (num.getSVGContext() == null) num.setSVGContext(clone1);
        //else clone1 = num.getSVGContext();


        //batik has a listener error here when remove and insert are called consecutively when text is changed by selection (DocumentListener fires both)
        num.setTextContent(newVal);

        Component comp = rightPanel.getComponent(0);
        JSVGCanvas canvas = (JSVGCanvas) comp;
        canvas.setSVGDocument(svgDoc);
        canvas.repaint();
    }


    public static class FootPanel extends InputPanel {

        public FootPanel(MainFrame parentFrame) {
            super("foot.svg", parentFrame, strDouble, strDouble, strDouble, strDouble, strDouble);
            setTitleLbl("Foot Measurements:");
            setNoteLbl("Note: measure how you plan to wear (with another pair of socks on)");
            setLabels("Circumference a:", "Circumference b:", "Length c:", "Length d:", "");
            //setDataTypes(strDouble, strDouble, strDouble, strDouble);
            setUnits(strCm, strCm, strCm, strCm, "");
            setToolTipText("<html>Measure where the foot bends.</html>", "Measure at 40% distance from toes", "<html>Measure from the heel crease</html>", "<html>Footprint length</html>", "");

            hideLastTextField();
            hideBackButton();

        }


    }

    public static class PatchPanel extends InputPanel {


        public PatchPanel(MainFrame parentFrame) {
            super("test_patch_square.svg", parentFrame, strDouble, strInt, strDouble, strInt, strDouble);
            setTitleLbl("Test Patch Measures:");
            setNoteLbl("Note: knit a test patch of size about 10 times 10 cm");
            setLabels("Height a:", "Height count b:", "Width c:", "Width count d:", "Stretch");
            //setDataTypes(strDouble, strInt, strDouble, strInt);
            setUnits(strCm, strStitches, strCm, strStitches, percent);
            setToolTipText("", "", "", "", "<html>How stretched the sock should be while worn. <br>While measuring this, do not let height decrease.</html>");

        }

    }
}
