package org;

import org.apache.batik.swing.JSVGCanvas;
import org.jetbrains.annotations.NotNull;
import org.w3c.dom.Element;
import org.w3c.dom.NamedNodeMap;
import org.w3c.dom.Node;
import org.w3c.dom.NodeList;
import org.w3c.dom.svg.SVGDocument;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.tree.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.IOException;
import java.util.ArrayList;

import static java.lang.Math.max;
import static org.Util.*;
import static org.Util.InstructionCheckBoxes.*;

import com.jidesoft.swing.*;
import org.w3c.dom.svg.SVGSVGElement;

public abstract class InstructionPanel extends JPanel{

    private final MainFrame mainFrame;
    private JPanel contentPane;
    private JPanel rightPanel;
    private JPanel leftPanel;
    private JPanel navPanel;
    private JPanel leftContentPane;
    private JPanel instructPanel;
    private JScrollPane instructPanelScroll;
    private JLabel titleLabel;
    int checkBoxesChecked = 0;


    private JLabel noteLabel;
    private JButton nextButton;
    private JButton backButton;

    private SVGDocument svgDoc;

    private static final String left = "Left ";

    public InstructionPanel(String filename, MainFrame parentFrame) {
        mainFrame = parentFrame;
        this.setLayout(new BorderLayout());
        this.add(contentPane, BorderLayout.CENTER);


        //aNum.getDocument().addDocumentListener(new InputPanel.TextChangeListener());

        nextButton.addActionListener(new InstructionPanel.BtnNextListener());
        backButton.addActionListener(new InstructionPanel.BtnPrevListener());

        double font = parentFrame.getFontSize();
        if (font > 0) {

            //updateFont(imgLbl, textSize);
            updateFont(titleLabel, font*1.2);
            updateFont(nextButton, font);
            updateFont(backButton, font);

            int pad1 = (int)Math.round(font*1.5);
            int pad2 = (int)Math.round(font*0.4);
            contentPane.setBorder(new EmptyBorder(pad1, pad1, pad1, pad1));
            leftContentPane.setBorder(new EmptyBorder(pad2, pad2, pad2, pad2));
            instructPanel = new JPanel(new BorderLayout());
            leftContentPane.add(instructPanel, BorderLayout.CENTER);


            if (filename != null && !filename.isEmpty()) {
                try {
                    SVGMetaPost converter = new SVGMetaPost(filename);
                    //SVGMetaPost converter = new SVGMetaPost( "test_patch.svg" );
                    SVGDocument svgDoc = (SVGDocument) converter.getSVGDocument();
                    displaySVG(svgDoc);

                } catch ( IOException e) {
                    throw new RuntimeException(e);
                }
            }


        }
        this.getInputMap().put(KeyStroke.getKeyStroke("SPACE"),"actionAdd");
        this.getInputMap().put(KeyStroke.getKeyStroke("BACK_SPACE"),"actionRemove");
        this.getActionMap().put("actionAdd",new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                checkNextCheckbox();
                highlightSvg();
            }
        });
        this.getActionMap().put("actionRemove",new AbstractAction() {

            @Override
            public void actionPerformed(ActionEvent e) {
                uncheckPreviousCheckbox();
                highlightSvg();
            }
        });

    }

    /**
     * @param svgDoc - set and display the SVGDocument
     */
    public void setSVG(SVGDocument svgDoc){
        this.svgDoc = svgDoc;
        displaySVG(svgDoc);
    }

    /**
     * @param svgDoc - display the SVGDocument on the right side of the panel
     */
    public void displaySVG(SVGDocument svgDoc){
        JSVGCanvas canvas = new JSVGCanvas();
        if ((rightPanel.getComponentCount() > 0) && rightPanel.getComponent(0) != null) {
            canvas = (JSVGCanvas) rightPanel.getComponent(0);
        }
        else{
            rightPanel.removeAll();
            rightPanel.add(canvas, BorderLayout.CENTER);
            canvas.setBackground(transparent);
        }
        canvas.setSVGDocument(svgDoc);
        canvas.revalidate();
        canvas.repaint();
    }

    private class BtnNextListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evt) {
            mainFrame.showNextPanel();

        }
    }
    private class BtnPrevListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evt) {

            mainFrame.showPreviousPanel();
        }
    }

    private class RadioListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent evt) {

            JRadioButton btn = (JRadioButton)evt.getSource();
            String label = btn.getText();
            updateToes(label.equals(left));
            resetChecked();
            mainFrame.revalidate();
            mainFrame.repaint();
        }
    }

    /**
     * For Toes class to override
     */
    public void updateToes(boolean mirrored){

    }

    public void setTitleLbl(String a) {
        titleLabel.setText(a);
    }

    public void setNoteLbl(String a) {
        noteLabel.setText(a);
    }

    public void hideNextButton() {
        nextButton.setVisible(false);
    }

    /**
     * Add the Left/Right radio button of the Toes panel
     */
    public void addRadio(){
        double font = mainFrame.getFontSize();
        JRadioButton left = new JRadioButton(InstructionPanel.left);
        JRadioButton right = new JRadioButton("Right ", true);
        updateFont(left, font);
        updateFont(right, font);

        ButtonGroup group = new ButtonGroup();
        group.add(left);
        group.add(right);

        Box buttonPanel = new Box(BoxLayout.X_AXIS);
        buttonPanel.add(left);
        buttonPanel.add(right);
        buttonPanel.setBorder(new EmptyBorder(0, 0, (int) (font/2), 0));

        leftContentPane.add(buttonPanel, BorderLayout.NORTH);

        left.addActionListener(new RadioListener());
        right.addActionListener(new RadioListener());
    }

    /**
     * Set the CheckBoxTree instructions on the left panel to the given vales
     * @param steps the main steps
     * @param substeps the substeps corresponding to the main steps (same length)
     */
    public void setCheckBoxes(ArrayList<String> steps, ArrayList<ArrayList<String>> substeps) {

        DefaultMutableTreeNode root = new DefaultMutableTreeNode("Root");
        double font = mainFrame.getFontSize();
        for (int i = 0; i < steps.size(); i++) {
            DefaultMutableTreeNode a = new DefaultMutableTreeNode(steps.get(i));
            if (substeps.size() > i) {
                for (String substep : substeps.get(i)) {
                    DefaultMutableTreeNode b = new DefaultMutableTreeNode(substep);
                    a.add(b);
                }
            }
            root.add(a);
        }

        CheckBoxTree checkBoxTree = getTree(root, font);

        instructPanel.removeAll();
        instructPanel.setLayout(new BorderLayout());
        instructPanelScroll = new JScrollPane(checkBoxTree);
        instructPanel.add(instructPanelScroll, BorderLayout.CENTER);

        checkBoxTree.getInputMap().put(KeyStroke.getKeyStroke("SPACE"),"actionAdd");
        checkBoxTree.getInputMap().put(KeyStroke.getKeyStroke("BACK_SPACE"),"actionRemove");
        checkBoxTree.getActionMap().put("actionAdd",new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                checkNextCheckbox();
                highlightSvg();
            }
        });
        checkBoxTree.getActionMap().put("actionRemove",new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                uncheckPreviousCheckbox();
                highlightSvg();
            }
        });
        selectFirst();
    }

    /**
     * highlight the next row in the svg based on the number of checkboxes checked
     */
    public void highlightSvg(){
        if (this.getClass().equals(InstructionPanel.Toes.class) && svgDoc != null) {
            Util.SquareSVG.highlightSvg(svgDoc, getChecked());
            displaySVG(svgDoc);
        }
    }

    /**
     * select (highlight) the first checkbox in the checkbox tree
     */
    void selectFirst(){
        CheckBoxTree checkBoxTree = (CheckBoxTree) instructPanelScroll.getViewport().getView();
        checkBoxTree.requestFocus();
        int[] indexes = findCheckbox(checkBoxTree, 0);
        TreePath tPath = new TreePath(getTreePath(checkBoxTree, indexes));
        checkBoxTree.setSelectionPath(tPath);
        checkBoxTree.scrollPathToVisible(tPath);
    }
    /**
     * resets the number of checkboxes checked to 0
     */
    public void resetChecked(){
        Util.SquareSVG.resetSVG(svgDoc, getChecked());
        checkBoxesChecked = 0;
        selectFirst();
        Util.SquareSVG.highlightSvg(svgDoc, getChecked());
    }

    /**
     * @return the number of checkboxes checked
     */
    int getChecked(){
        return checkBoxesChecked;
    }

    /**
     * increases the number of checkboxes checked if the next unchecked checkbox exists
     */
    void increaseChecked(CheckBoxTree checkBoxTree){
        int[] indexes = findCheckbox(checkBoxTree, getChecked());
        if (indexes != null) checkBoxesChecked++;
    }

    /**
     * decreases the number of checked checkboxes if there is any
     */
    void decreaseChecked(){
        if (getChecked() > 0) checkBoxesChecked--;
    }

    /**
     * Do the actions associated with checking a checkbox (redrawing checkBoxTree)
     */
    public void checkNextCheckbox() {

        CheckBoxTree checkBoxTree = (CheckBoxTree) instructPanelScroll.getViewport().getView();
        TreeModel model= checkBoxTree.getCheckBoxTreeSelectionModel().getModel();

        int[] indexes = findCheckbox(checkBoxTree, checkBoxesChecked);
        if (indexes != null) {
            Object [] path = getTreePath(checkBoxTree, indexes);

            checkBoxTree.getCheckBoxTreeSelectionModel().addSelectionPath(new TreePath(path));
            Object[]  nodes = getShiftedTreePath(checkBoxTree, indexes, 1);
            if (nodes != null) {
                TreePath tPath = new TreePath(nodes);
                checkBoxTree.setSelectionPath(tPath);
                checkBoxTree.scrollPathToVisible(tPath);
            }
            increaseChecked(checkBoxTree);

            if ((path.length == 3) && (model.getIndexOfChild(path[1], path[2]) == model.getChildCount(path[1]) - 1)) {
                TreePath tPath = new TreePath(path);
                checkBoxTree.getCheckBoxTreeSelectionModel().addSelectionPath(tPath);
                checkBoxTree.collapsePath(tPath);
            }
        }
        checkBoxTree.revalidate();
        checkBoxTree.repaint();
    }

    /**
     * Do the actions associated with unchecking a checkbox (redrawing checkBoxTree)
     */
    public void uncheckPreviousCheckbox() {

        CheckBoxTree checkBoxTree = (CheckBoxTree) instructPanelScroll.getViewport().getView();
        TreeModel model = checkBoxTree.getCheckBoxTreeSelectionModel().getModel();

        decreaseChecked();
        int[] indexes = findCheckbox(checkBoxTree, getChecked());
        if (indexes != null) {
            Object[] path = getTreePath(checkBoxTree, indexes);
            TreePath tPath = new TreePath(path);
            checkBoxTree.getCheckBoxTreeSelectionModel().removeSelectionPath(tPath);
            checkBoxTree.setSelectionPath(tPath);
            checkBoxTree.scrollPathToVisible(tPath);

            if ((path.length == 3) && (model.getIndexOfChild(path[1], path[2]) == model.getChildCount(path[1]) - 1)) {
                checkBoxTree.getCheckBoxTreeSelectionModel().removeSelectionPath(new TreePath(new Object[]{path[0], path[1]}));
            }
        }
        checkBoxTree.revalidate();
        checkBoxTree.repaint();

    }

    public static class StartSock extends InstructionPanel {

        public StartSock(MainFrame parentFrame, int[] data) {
            super("",  parentFrame);
            int stitchesCast = data[0];
            int ribbedRows = data[1];
            int plainRowsNr = data[2];

            setTitleLbl("Instructions:");
            setNoteLbl("Note: Press space to mark the next point done, and back button to undo the previous point");
            ArrayList<String> mainPoints = new ArrayList<>();
            mainPoints.add("Cast "+ stitchesCast + " stitches");
            double st = stitchesCast/4.0;
            int stMore = (int)Math.ceil(st);
            int stLess = (int)Math.floor(st);

            mainPoints.add("Divide the stitches evenly on 4 knitting needles: ("+ stMore + ", " + stLess + ", " + stMore + ", " + stLess +")");
            mainPoints.add("Knit circular rib stitch for "+ ribbedRows + " rounds");
            mainPoints.add("Knit plainly for "+ plainRowsNr + " more rounds");

            ArrayList<ArrayList<String>> subPoints = new ArrayList<>();
            subPoints.add(new ArrayList<>()); //the first two main points do not need subpoints
            subPoints.add(new ArrayList<>());
            ArrayList<String> ribRows = new ArrayList<>();
            for (int i = 0; i < ribbedRows; i++) {
                ribRows.add("For one round, intermittently knit and purl 1");
            }
            subPoints.add(ribRows);
            ArrayList<String> plainRows = new ArrayList<>();
            for (int i = 0; i < plainRowsNr; i++) {
                plainRows.add("Knit one round");
            }
            subPoints.add(plainRows);

            setCheckBoxes(mainPoints, subPoints);
        }
    }

    public static class SockHeel extends InstructionPanel {

        public SockHeel(MainFrame parentFrame, int[] data) {

            super("foot_knit.svg",  parentFrame);
            int heelWidth = data[0];
            int heelHeight = data[1];
            int heelMid = data[2];
            int heelSide = (heelWidth - heelMid)/2;

            setTitleLbl("Heel:");
            setNoteLbl("Note: Press space to mark the next point done, and back button to undo the previous point");
            ArrayList<String> mainPoints = getMainPoints(heelWidth, heelHeight, heelMid, heelSide);

            ArrayList<ArrayList<String>> subPoints = new ArrayList<>();
            subPoints.add(getHeelExtension(heelWidth, heelHeight));
            subPoints.add(new ArrayList<>()); //the second main point does not have subpoints
            subPoints.add(getHeelContraction(heelHeight, heelMid, heelSide));

            ArrayList<String> corrections = new ArrayList<>();
            corrections.add("If knit size has changed, go back and adjust test patch values to get updated instructions");
            corrections.add("Redo as needed (no need to redo the parts that still fit).");
            subPoints.add(corrections);

            setCheckBoxes(mainPoints, subPoints);
        }

        private static @NotNull ArrayList<String> getHeelContraction(int heelHeight, int heelMid, int heelSide) {
            ArrayList<String> heelContraction = new ArrayList<>();
            for (int i = 0; i < 2* heelSide -1; i++) { //the total number of contractions must be 2d (d on left and right), but we exclude the first
                String instr = "";

                if ((heelHeight +i+1)%2 == 0){ // 1 row was added in main points
                    instr += "Knit "+ (heelMid -1) + " stitches, then knit 2 stitches together (ssk)";
                }
                else{
                    instr += "Purl "+ (heelMid -1) + " stitches, then purl 2 stitches together";
                }
                if (i != 2* heelSide -2){
                    instr += ", turn around";
                }
                heelContraction.add(instr);
            }
            return heelContraction;
        }
        private static @NotNull ArrayList<String> getMainPoints(int heelWidth, int heelHeight, int heelMid, int heelSide) {
            ArrayList<String> mainPoints = new ArrayList<>();
            mainPoints.add("Knit 2 needles ("+ heelWidth + " stitches) for "+ heelHeight + " rows"); // b= 25
            if (heelHeight%2 == 0){
                mainPoints.add("Knit "+ (heelSide + heelMid -1) + " stitches, then knit 2 stitches together (ssk), turn around");
            }
            else{
                mainPoints.add("Purl "+ (heelSide + heelMid -1) + " stitches, then purl 2 stitches together, turn around");
            }
            mainPoints.add("Knit the rest of the heel contractions as follows:");
            mainPoints.add("Try on the heel and make sure it fits as depicted");
            return mainPoints;
        }
        private static @NotNull ArrayList<String> getHeelExtension(int heelWidth, int heelHeight) {
            ArrayList<String> heelExtension = new ArrayList<>();
            for (int i = 0; i < heelHeight; i++) {
                if (i % 2 == 0){
                    heelExtension.add("Knit "+ heelWidth + " stitches, turn around");
                }
                else{
                    heelExtension.add("Purl "+ heelWidth + " stitches, turn around");
                }
            }
            return heelExtension;
        }
    }

    public static class HeelTriangles extends InstructionPanel {

        public HeelTriangles(MainFrame parentFrame, int[] data) {
            super("foot_knit_tri.svg",  parentFrame);
            int takenUp = data[0];
            int heelHeight = data[1];
            int eighthCirc = data[2];
            int heelMid = data[3];
            double perRowFromTaken = (double)(takenUp)/eighthCirc;


            setTitleLbl("Heel triangles:");
            setNoteLbl("Note: Press space to mark the next point done, and back button to undo the previous point");
            ArrayList<String> mainPoints = new ArrayList<>();

            if ((heelHeight +1)%2 == 0){
                mainPoints.add("From the side of the heel, take up (knit) " + takenUp + " stitches");
                mainPoints.add("Knit one additional stitch, turn around");
            }
            else{
                mainPoints.add("From the side of the heel, take up (purl) " + takenUp + " stitches");
                mainPoints.add("Purl one additional stitch, turn around");
            }

            mainPoints.add("Knit the triangle as follows (illustration):");

            if (heelHeight%2 == 0){
                mainPoints.add("Knit " + heelMid + " stitches (underside of the heel)");
                mainPoints.add("From the side of the heel, take up (knit) " + takenUp + " stitches");
                mainPoints.add("Knit one additional stitch, turn around");
            }
            else{
                mainPoints.add("Purl " + heelMid + " stitches (underside of the heel)");
                mainPoints.add("From the other side of the heel, take up (purl) " + takenUp + " stitches");
                mainPoints.add("Purl one additional stitch, turn around");
            }
            mainPoints.add("Knit the second triangle as follows:");

            ArrayList<ArrayList<String>> subPoints = new ArrayList<>();
            subPoints.add(new ArrayList<>());
            subPoints.add(new ArrayList<>());
            subPoints.add(getTriangle(heelHeight, eighthCirc, perRowFromTaken, 0));
            subPoints.add(new ArrayList<>());
            subPoints.add(new ArrayList<>());
            subPoints.add(new ArrayList<>());
            subPoints.add(getTriangle(heelHeight, eighthCirc, perRowFromTaken, 1));

            if (heelHeight%2 == 0){ //if heelHeight is odd, then after the second triangle, we are facing the right way (about to knit the heel)
                mainPoints.add("Purl " + (heelMid + takenUp + eighthCirc + 1) + " stitches, turn around");
                mainPoints.add("Knit " + (takenUp + eighthCirc + 1) + " stitches");
                subPoints.add(new ArrayList<>());
                subPoints.add(new ArrayList<>());
            }

            setCheckBoxes(mainPoints, subPoints);

        }

        // triangleNr should be 0 for the first and 1 for the second triangle

        /**
         * Creates the subpoints for the little triangles next to heel
         * @param heelHeight - heel rows knitted
         * @param eighthCirc - eighth of the ankle stitches
         * @param perRowFromTaken - double value for how many stitches from taken up should be added per triangle row
         * @param triangleNr - 0 for the first and 1 for the second triangle
         */
        private static @NotNull ArrayList<String> getTriangle(int heelHeight, int eighthCirc, double perRowFromTaken, int triangleNr) {
            ArrayList<String> triangle = new ArrayList<>();
            double stitches = 1; //in the first row, we added one stitch
            for (int i = 0; i < 2*eighthCirc -1; i++) { //total number of rows is 2*eighthCirc, but the first is done
                if (i % 2 == 0){
                    stitches += perRowFromTaken;
                }
                else {
                    stitches += 1;
                }
                String instruction = "";
                if ((heelHeight + triangleNr +i)%2 == 0){ //
                    instruction = instruction + "Knit ";
                }
                else{
                    instruction = instruction + "Purl ";
                }
                instruction = instruction + (int)Math.round(stitches) + " stitches";
                if (i != 2*eighthCirc -2){
                    instruction = instruction + ", turn around";
                }

                triangle.add(instruction);
            }
            return triangle;
        }

    }

    public static class SockBody extends InstructionPanel {

        public SockBody(MainFrame parentFrame, ArrayList<Integer> data, int heelMid, int finalRoundStitches) {
            super("",  parentFrame);

            setTitleLbl("Body of the sock:");
            setNoteLbl("Note: Press space to mark the next point done, and back button to undo the previous point");
            ArrayList<String> mainPoints = new ArrayList<>();
            ArrayList<ArrayList<String>> subPoints = new ArrayList<>();
            mainPoints.add("The bottom of the heel (" + heelMid + " stitches) should be upcoming" );
            mainPoints.add("Arrange it on one separate knitting needle (heel needle)" );
            mainPoints.add("Knit 1 stitch more to the right needle" );
            mainPoints.add("Carry one from the left side of the heel needle to an adjacent needle" );
            mainPoints.add("On this page, knit contractions only adjacent to the heel needle" );

            subPoints.add(new ArrayList<>());
            subPoints.add(new ArrayList<>());
            subPoints.add(new ArrayList<>());
            subPoints.add(new ArrayList<>());
            subPoints.add(new ArrayList<>());

            for (int i=0; i<data.size(); i++){
                String instruction = "Knit "+ (data.get(i)+1) + " rounds";
                if(i != data.size()-1){
                    instruction += ", last round with a pair of contractions";
                }
                instruction += ":";
                mainPoints.add(instruction);
                ArrayList<String> points = new ArrayList<>();
                for (int j = 0; j < data.get(i); j++) {
                    points.add("Knit 1 round");
                }
                if(i != data.size()-1) {
                    points.add("Knit 1 round with two contractions: ssk on the left side of the heel needle and k2tog on the right");
                }
                subPoints.add(points);

            }
            mainPoints.add("Knit " + finalRoundStitches + " stitches and end up on the left side of the sock");
            setCheckBoxes(mainPoints, subPoints);
        }
    }

    public static class Toes extends InstructionPanel {

        static final int sq = 12;//square size in the svg
        final ArrayList<int[]> data;

        //rowData should include pairs of ints denoting the x coordinate of the row and the length of the row
        // the first element of rowData should denote the bottom row, etc.
        public Toes(MainFrame parentFrame, ArrayList<int[]> rowData) {
            super("",  parentFrame);
            data = rowData;

            setTitleLbl("Toes:");

            updateToes(false);
            addRadio();
            hideNextButton();

        }

        /**
         * Redraw the CheckBoxTree and svg for the Toes panel
         * @param mirrored - left foot toe pattern is shown if mirrored is true, right if false
         */
        public void updateToes(boolean mirrored){

            if (data != null && !data.isEmpty() ){
                ArrayList<String> mainPoints = new ArrayList<>();
                mainPoints.add("Knit " + data.size() + " rounds as on pattern (sock from below):");

                ArrayList<ArrayList<String>> subPoints = new ArrayList<>();
                subPoints.add(addSubpoints(data, mirrored));
                setCheckBoxes(mainPoints, subPoints);

                if(data.size() <= 500 && data.getFirst()[0] <= 500){
                    createImage(data, mirrored);
                    resetChecked();
                    highlightSvg();
                }
            }
        }

        /**
         * Creates and displays the svg image of the toe knitting pattern, uses an existing svg file as base
         * @param rowData - calculated starting-point and length of each row from Calculator
         * @param mirrored - whether to draw the left foot toe (instead of the right one)
         */
        private void createImage(ArrayList<int[]> rowData, boolean mirrored){
            try {
                if (rowData == null || rowData.isEmpty()) return;
                SVGMetaPost converter = new SVGMetaPost("square.svg");
                SVGDocument doc = (SVGDocument) converter.getSVGDocument();
                SVGSVGElement root = doc.getRootElement();
                NamedNodeMap root_attributes = root.getAttributes();
                int margin = 60;
                int width = sq*rowData.getFirst()[1] + margin;
                int height = max(sq*rowData.size(), 100);

                root_attributes.getNamedItem("width").setNodeValue((width+1)+"mm");
                root_attributes.getNamedItem("width").setNodeValue((height+1)+"mm");
                root_attributes.getNamedItem("viewBox").setNodeValue("0 0 "+ (width+1)+" "+(height+1) );

                Element knit = doc.getElementById("knit");
                Element right2 = doc.getElementById("right2");
                Element left2 = doc.getElementById("left2");
                Element right3 = doc.getElementById("right3");
                Element left3 = doc.getElementById("left3");
                Element layer1 = doc.getElementById("layer1");
                Node layer = layer1.cloneNode(false);
                System.out.println("children of cloned layer" +layer.getChildNodes());

                for (int i = 0; i < rowData.size(); i++) {
                    int[] row = rowData.get(i);
                    //int[] next_row = rowData.get(i+1);
                    int[] prev_row = rowData.get(i);
                    if (i != 0){prev_row = rowData.get(i-1);}
                    int y = height - sq*(i+1);
                    int x0 = margin + sq*row[0]; //the x coordinate of the first square
                    if (mirrored) x0 = sq*row[0];
                    int xn = x0 + (row[1] - 1)*sq; //the x coordinate of the last square
                    int deltaFirst = row[0] - prev_row[0]; // the difference in starting points
                    int deltaLast = prev_row[0] + prev_row[1] - (row[0] + row[1]); //the difference in last squares

                    Node g = layer.cloneNode(false);
                    NamedNodeMap att = g.getAttributes();
                    att.getNamedItem("id").setNodeValue("row"+i);
                    root.appendChild(g);

                    if (deltaFirst >= 2){
                        if (mirrored) addCopy(g, right3, width-x0-sq, y, deltaFirst+1);
                        else addCopy(g, left3, x0, y, deltaFirst+1);
                    }
                    else if (deltaFirst == 1){
                        if (mirrored) addCopy(g, right2, width-x0-sq, y);
                        else addCopy(g, left2, x0, y);
                    }
                    if (deltaLast >= 2){
                        if (mirrored) addCopy(g, left3, width-xn-sq, y, deltaLast+1);
                        else addCopy(g, right3, xn, y, deltaLast+1);
                    }
                    else if (deltaLast == 1){
                        if (mirrored) addCopy(g, left2, width-xn-sq, y);
                        else addCopy(g, right2, xn, y);
                    }
                    for (int j = 0; j < row[1]; j++) {
                        if (j == 0 && deltaFirst >= 1) continue; //first one is already done in this case
                        if (j == (row[1]-1) && deltaLast >= 1) continue;
                        if (mirrored) addCopy(g, knit, width-(x0 + j*sq)-sq, y);
                        else addCopy(g, knit, x0 + j*sq, y);
                    }
                }
                setSVG(doc);

            } catch ( IOException e) {
                throw new RuntimeException(e);
            }

        }

        /**
         * Adds a copy of node e to parent at coordinates x and y
         */
        private void addCopy(Node parent, Element e, int x, int y){
            Node newNode = e.cloneNode(true);
            NamedNodeMap attributes = newNode.getAttributes();
            attributes.getNamedItem("transform").setNodeValue("translate("+ x +", " + y +")");
            parent.appendChild(newNode);
        }

        /**
         *  Adds a copy of the symbol for contracting more than 2 loops to parent at coordinates x and y
         * @param e - a left/right node depicting the symbol for contracting more than 2 loops
         * @param contractionNr - the number of loops to be contracted
         */
        private void addCopy(Node parent, Element e, int x, int y, int contractionNr){
            Node newNode = e.cloneNode(true);
            NamedNodeMap attributes = newNode.getAttributes();
            attributes.getNamedItem("transform").setNodeValue("translate("+ x +", " + y +")");
            NodeList nodes = newNode.getChildNodes();
            for (int i = nodes.getLength()-1; i >= 0; i--) {
                Node n =  nodes.item(i);
                if (n.getNodeType() == Node.ELEMENT_NODE) {
                    assert (n.getNodeName().equals("text")); // last child of g should be a text node
                    n.setTextContent(String.valueOf(contractionNr));
                    break;
                }
            }
            parent.appendChild(newNode);
        }

        /**
         * Generate the checkboxes for the toe knitting pattern
         * @param rowData - calculated starting-point and length of each row from Calculator
         * @param mirrored - set true to get the left foot toe pattern and false for right
         */
        private ArrayList<String> addSubpoints(ArrayList<int[]> rowData, boolean mirrored){
            ArrayList<String> subPoints = new ArrayList<>();

            for (int i = 0; i < rowData.size(); i++) {
                int[] row = rowData.get(i);
                int[] prev_row = rowData.get(i);
                if (i != 0){prev_row = rowData.get(i-1);}
                int deltaFirst = row[0] - prev_row[0]; // the difference in starting points
                int deltaLast = prev_row[0] + prev_row[1] - (row[0] + row[1]); //the difference in last squares

                String instruction = "";
                if (deltaFirst + deltaLast ==0) instruction += "Knit one round (" + 2*row[1] + " stitches)";
                else {
                    if ((mirrored && (deltaFirst >= 1)) || (!mirrored && (deltaLast >= 1))) {
                        if (mirrored) instruction += "S" + "s".repeat(deltaFirst) + "k";
                        else instruction += "S" + "s".repeat(deltaLast) + "k";
                    }
                    int knitSt = row[1];
                    if (deltaFirst > 0) knitSt--;
                    if (deltaLast > 0) knitSt--;
                    if (knitSt > 0) {
                        if (instruction.isEmpty()) instruction += "Knit " + knitSt;
                        else instruction += ", knit " + knitSt;
                    }
                    if ((mirrored && (deltaLast >= 1)) || (!mirrored && (deltaFirst >= 1))) {
                        int delta = deltaFirst;
                        if (mirrored) delta = deltaLast;
                        if (instruction.isEmpty()) instruction += "K" + (delta + 1) + "tog, " + ("s".repeat(delta + 1)) + "k";
                        else instruction += ", k" + (delta + 1) + "tog, " + ("s".repeat(delta + 1)) + "k";
                    }
                    if (knitSt > 0) {
                        instruction += ", knit " + knitSt;
                    }
                    if ((mirrored && (deltaFirst >= 1)) || (!mirrored && (deltaLast >= 1))) {
                        if (mirrored) instruction += ", k" + (deltaFirst + 1) + "tog";
                        else instruction += ", k" + (deltaLast + 1) + "tog";
                    }
                }
                subPoints.add(instruction);
            }
            subPoints.add("Closing the final row we leave as an exercise");
            return subPoints;
        }
    }
}
