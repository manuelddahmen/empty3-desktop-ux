/*
 *
 *  *
 *  *  * Copyright (c) 2026. Manuel Daniel Dahmen
 *  *  *
 *  *  *
 *  *  *    Copyright 2026 Manuel Daniel Dahmen
 *  *  *
 *  *  *    Licensed under the Apache License, Version 2.0 (the "License");
 *  *  *    you may not use this file except in compliance with the License.
 *  *  *    You may obtain a copy of the License at
 *  *  *
 *  *  *        http://www.apache.org/licenses/LICENSE-2.0
 *  *  *
 *  *  *    Unless required by applicable law or agreed to in writing, software
 *  *  *    distributed under the License is distributed on an "AS IS" BASIS,
 *  *  *    WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 *  *  *    See the License for the specific language governing permissions and
 *  *  *    limitations under the License.
 *  *
 *  *
 *
 *
 *
 *  * Created by Manuel D Dahmen 2026
 *
 *
 */

package one.empty3.apps.morph;

import one.empty3.apps.gui.GuiI18nSettings;
import one.empty3.library.CopyRepresentableError;
import one.empty3.library.Point3D;
import one.empty3.library.StructureMatrix;

import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * @author Manuel D. Dahmen
 * This class represents a panel for displaying and editing 3D points with UV coordinates in a grid format.
 * It extends the javax.swing.JPanel class.
 */
public class PanelPoint3DUVGridIJ extends JPanel {
    private static final String BUNDLE_NAME = "one.empty3.apps.gui.gui";
    private ImageControls imageControls;
    private DataPoint dataPoint;
    private JLabel label1;
    private JTextField textFieldI;
    private JLabel label3;
    private JTextField textFieldU;
    private JLabel label5;
    private JTextField textFieldX;
    private JComboBox<String> comboBox1;
    private JLabel label2;
    private JTextField textFieldJ;
    private JLabel label4;
    private JTextField textFieldV;
    private JLabel label7;
    private JTextField textFieldY;
    private JCheckBox checkBoxUv;
    private JCheckBox checkBoxMorphing;
    private JCheckBox checkBoxNoDeformation;
    private JComboBox<String> comboBoxShape;

    public PanelPoint3DUVGridIJ() {
        initComponents();
    }

    public DataPoint getDataPoint() {
        return dataPoint;
    }

    public void loadDataPoint() {
        if (dataPoint == null)
            dataPoint = new DataPoint();
        getDataPoint().point = imageControls.getGrid().getData2d()
                .get(imageControls.getXgrid()).get(imageControls.getYgrid());
        getDataPoint().uv = new Point3D(imageControls.getGridUv().getData2d().get(
                imageControls.getXgrid()).get(imageControls.getYgrid()));
        getDataPoint().i = imageControls.getXgrid();
        getDataPoint().j = imageControls.getYgrid();
    }

    public boolean getCheckboxMorphing() {
        return checkBoxMorphing.isSelected();
    }

    public void setImageControls(ImageControls imageControls) {
        this.imageControls = imageControls;
    }

    public JLabel getLabel1() {
        return label1;
    }

    public JTextField getTextFieldI() {
        return textFieldI;
    }

    public JLabel getLabel3() {
        return label3;
    }

    public JTextField getTextFieldU() {
        return textFieldU;
    }

    public JLabel getLabel5() {
        return label5;
    }

    public JTextField getTextFieldX() {
        return textFieldX;
    }

    public JComboBox<String> getComboBox1() {
        return comboBox1;
    }

    public JLabel getLabel2() {
        return label2;
    }

    public JTextField getTextFieldJ() {
        return textFieldJ;
    }

    public JLabel getLabel4() {
        return label4;
    }

    public JTextField getTextFieldV() {
        return textFieldV;
    }

    public JLabel getLabel7() {
        return label7;
    }

    public JTextField getTextFieldY() {
        return textFieldY;
    }

    private void textFieldIPropertyChange(PropertyChangeEvent e) {
        getTextFieldI().setText("" + Double.parseDouble("" + e.getOldValue()));
        saveDataPoint();
        getTextFieldI().setText("" + Double.parseDouble("" + e.getNewValue()));
        loadDataPoint();
    }

    private void textFieldJPropertyChange(PropertyChangeEvent e) {
        getTextFieldJ().setText("" + Double.parseDouble("" + e.getOldValue()));
        saveDataPoint();
        getTextFieldJ().setText("" + Double.parseDouble("" + e.getNewValue()));
        loadDataPoint();
    }

    private void saveDataPoint() {
        if (dataPoint != null) {
            imageControls.getGrid().getData2d().get(dataPoint.i).set(dataPoint.j, dataPoint.point);
            imageControls.getGridUv().getData2d().get(dataPoint.i).set(dataPoint.j, dataPoint.uv);
            try {
                if (checkBoxUv.isSelected()) {
                    imageControls.getGridUv().getData2d().get(dataPoint.i)
                            .set(dataPoint.j,
                                    ((Point3D) dataPoint.point.copy()).multDot(
                                            new Point3D((double) imageControls.getResX(),
                                                    (double) imageControls.getResY(), 0d)));
                }
            } catch (CopyRepresentableError | IllegalAccessException | InstantiationException e) {
                throw new RuntimeException(e);
            }
        }
    }

    private void textFieldUPropertyChange(PropertyChangeEvent e) {
        try {
            dataPoint.uv = new Point3D(Double.parseDouble(getTextFieldU().getText()),
                    dataPoint.uv.getY(), dataPoint.uv.getZ());
            saveDataPoint();
        } catch (NumberFormatException ex) {
        }
    }

    private void textFieldVPropertyChange(PropertyChangeEvent e) {
        try {
            dataPoint.uv = new Point3D(dataPoint.uv.getX(),
                    Double.parseDouble(getTextFieldU().getText()), dataPoint.uv.getZ());
            saveDataPoint();
        } catch (NumberFormatException ex) {
        }
    }

    private void textFieldXPropertyChange(PropertyChangeEvent e) {
        try {
            dataPoint.point = new Point3D(Double.parseDouble(getTextFieldX().getText()),
                    dataPoint.point.getY(), dataPoint.point.getZ());
            saveDataPoint();
        } catch (NumberFormatException ex) {
        }
    }

    private void textFieldYPropertyChange(PropertyChangeEvent e) {
        try {
            dataPoint.point = new Point3D(dataPoint.point.getX(),
                    Double.parseDouble(getTextFieldY().getText()), dataPoint.point.getZ());
            saveDataPoint();
        } catch (NumberFormatException ex) {
        }
    }

    private void shape(ActionEvent event) {
        switch (((JComboBox<?>) (event.getSource())).getSelectedIndex()) {
            case 0 -> Logger.getAnonymousLogger().log(Level.INFO, "Model 1");
            case 1 -> Logger.getAnonymousLogger().log(Level.INFO, "Model 2");
            case 2, 3 -> Logger.getAnonymousLogger().log(Level.INFO, "Model 3");
        }
        imageControls.setModelIndex((((JComboBox<?>) (event.getSource())).getSelectedIndex()));
    }

    private void comboBoxAction(ActionEvent e) {
        ImageControls imageControls1 = imageControls.getMorphUI().getImageControls1();
        ImageControls imageControls2 = imageControls.getMorphUI().getImageControls2();
        StructureMatrix<Point3D>[] imageControlsArr = new StructureMatrix[]{
                imageControls1.getGrid(), imageControls1.getGridUv(),
                imageControls2.getGrid(), imageControls2.getGridUv()};
        switch (((JComboBox<?>) (e.getSource())).getSelectedIndex()) {
            case 0:
                saveDataPoint();
                break;
            case 1:
                for (StructureMatrix<Point3D> grid : imageControlsArr) {
                    grid.delete(imageControls.getYgrid(), StructureMatrix.INSERT_ROW);
                    grid.delete(imageControls.getYgrid(), StructureMatrix.INSERT_ROW);
                    imageControls1.setYgrid(imageControls.getYgrid() - 1);
                    imageControls2.setYgrid(imageControls.getYgrid() - 1);
                }
                break;
            case 2:
                for (StructureMatrix<Point3D> grid : imageControlsArr) {
                    grid.delete(imageControls.getXgrid(), StructureMatrix.INSERT_COL);
                }
                imageControls1.setXgrid(imageControls.getXgrid() - 1);
                imageControls2.setXgrid(imageControls.getXgrid() - 1);
                break;
            case 3:
                try {
                    for (StructureMatrix<Point3D> grid : imageControlsArr) {
                        grid.insert(imageControls.getXgrid(), StructureMatrix.INSERT_COL, Point3D.O0);
                        int x = imageControls.getXgrid();
                        for (int y = 0; y < grid.getData2d().get(x).size(); y++) {
                            Point3D p1;
                            Point3D p2;
                            if (x == 0) {
                                p1 = grid.getElem(x + 1, y);
                                p2 = grid.getElem(x + 1, y);
                            } else if (x == grid.getData2d().size() - 1) {
                                p1 = grid.getElem(x - 1, y);
                                p2 = grid.getElem(x - 1, y);
                            } else {
                                p1 = grid.getElem(x - 1, y);
                                p2 = grid.getElem(x + 1, y);
                            }
                            Point3D p = p1.plus(p2).mult(0.5);
                            grid.setElem(p, x, y);
                        }
                    }
                } catch (IndexOutOfBoundsException ex) {
                    ex.printStackTrace();
                }
                break;
            case 4:
                try {
                    for (StructureMatrix<Point3D> grid : imageControlsArr) {
                        grid.insert(imageControls.getYgrid(), StructureMatrix.INSERT_ROW, Point3D.O0);
                        int y = imageControls.getYgrid();
                        for (int x = 0; x < grid.getData2d().size(); x++) {
                            Point3D p1;
                            Point3D p2;
                            if (y == 0) {
                                p1 = grid.getElem(x, y + 1);
                                p2 = grid.getElem(x, y + 1);
                            } else if (y == grid.getData2d().get(x).size() - 1) {
                                p1 = grid.getElem(x, y - 1);
                                p2 = grid.getElem(x, y - 1);
                            } else {
                                p1 = grid.getElem(x, y - 1);
                                p2 = grid.getElem(x, y + 1);
                            }
                            Point3D p = p1.plus(p2).mult(0.5);
                            grid.setElem(p, x, y);
                        }
                    }
                } catch (IndexOutOfBoundsException ex) {
                    ex.printStackTrace();
                }
                break;
        }
        loadDataPoint();
    }

    public JCheckBox getCheckBoxUv() {
        return checkBoxUv;
    }

    public JCheckBox getCheckBoxMorphing() {
        return checkBoxMorphing;
    }

    public JCheckBox getCheckBoxNoDeformation() {
        return checkBoxNoDeformation;
    }

    private void noDeformation(ActionEvent e) {
        if (getCheckBoxNoDeformation().isSelected()) {
            getCheckBoxMorphing().setSelected(false);
            getCheckBoxUv().setSelected(false);
        } else {
            getCheckBoxMorphing().setSelected(true);
            getCheckBoxUv().setSelected(true);
        }
    }

    public JComboBox<String> getComboBoxShape() {
        return comboBoxShape;
    }

    private static GridBagConstraints gbc(int x, int y, double weightx) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = x;
        c.gridy = y;
        c.weightx = weightx;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(2, 4, 2, 4);
        return c;
    }

    private void initComponents() {
        label1 = new JLabel();
        textFieldI = new JTextField(4);
        label3 = new JLabel();
        textFieldU = new JTextField(6);
        label5 = new JLabel();
        textFieldX = new JTextField(6);
        comboBox1 = new JComboBox<>();
        label2 = new JLabel();
        textFieldJ = new JTextField(4);
        label4 = new JLabel();
        textFieldV = new JTextField(6);
        label7 = new JLabel();
        textFieldY = new JTextField(6);
        checkBoxUv = new JCheckBox();
        checkBoxMorphing = new JCheckBox();
        checkBoxNoDeformation = new JCheckBox();
        comboBoxShape = new JComboBox<>();

        setLayout(new GridBagLayout());

        textFieldI.addPropertyChangeListener("changedI", this::textFieldIPropertyChange);
        textFieldU.addPropertyChangeListener("changedU", this::textFieldUPropertyChange);
        textFieldX.addPropertyChangeListener("changedX", this::textFieldXPropertyChange);

        comboBox1.setModel(new DefaultComboBoxModel<>(new String[]{
                "Update",
                "Delete row",
                "Delete column",
                "Insert column",
                "Insert row"
        }));
        comboBox1.addActionListener(this::comboBoxAction);

        textFieldJ.addPropertyChangeListener("changedJ", this::textFieldJPropertyChange);
        textFieldV.addPropertyChangeListener("changedV", this::textFieldVPropertyChange);
        textFieldY.addPropertyChangeListener("changedY", this::textFieldYPropertyChange);

        checkBoxNoDeformation.setSelected(true);
        checkBoxNoDeformation.addActionListener(this::noDeformation);

        comboBoxShape.setModel(new DefaultComboBoxModel<>(new String[]{
                "1", "2", "3", "4"
        }));
        comboBoxShape.addActionListener(this::shape);

        add(label1, gbc(0, 0, 0.0));
        add(textFieldI, gbc(1, 0, 1.0));
        add(label3, gbc(2, 0, 0.0));
        add(textFieldU, gbc(3, 0, 1.0));
        add(label5, gbc(4, 0, 0.0));
        add(textFieldX, gbc(5, 0, 1.0));
        add(comboBox1, gbc(6, 0, 1.0));

        add(label2, gbc(0, 1, 0.0));
        add(textFieldJ, gbc(1, 1, 1.0));
        add(label4, gbc(2, 1, 0.0));
        add(textFieldV, gbc(3, 1, 1.0));
        add(label7, gbc(4, 1, 0.0));
        add(textFieldY, gbc(5, 1, 1.0));

        JPanel optionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        optionsPanel.add(checkBoxUv);
        optionsPanel.add(checkBoxMorphing);
        optionsPanel.add(checkBoxNoDeformation);
        optionsPanel.add(comboBoxShape);
        add(optionsPanel, gbc(6, 1, 1.0));

        GuiI18nSettings.registerLanguageListener(this::initComponentsI18n);
        initComponentsI18n();
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        label1.setText(GuiI18nSettings.getString(bundle, "PanelPoint3DUVGridIJ.label1.text", "i"));
        label3.setText(GuiI18nSettings.getString(bundle, "PanelPoint3DUVGridIJ.label3.text", "u"));
        label5.setText(GuiI18nSettings.getString(bundle, "PanelPoint3DUVGridIJ.label5.text", "x"));
        label2.setText(GuiI18nSettings.getString(bundle, "PanelPoint3DUVGridIJ.label2.text", "j"));
        label4.setText(GuiI18nSettings.getString(bundle, "PanelPoint3DUVGridIJ.label4.text", "v"));
        label7.setText(GuiI18nSettings.getString(bundle, "PanelPoint3DUVGridIJ.label7.text", "y"));
        checkBoxUv.setText(GuiI18nSettings.getString(bundle, "PanelPoint3DUVGridIJ.checkBoxUv.text", "Text (u,v)"));
        checkBoxMorphing.setText(GuiI18nSettings.getString(bundle, "PanelPoint3DUVGridIJ.checkBoxMorphing.text", "Morphing"));
        checkBoxNoDeformation.setText(GuiI18nSettings.getString(bundle, "PanelPoint3DUVGridIJ.checkBoxNoDeformation.text", "Don't deform"));
    }

    class DataPoint {
        int i, j;
        Point3D point, uv;
    }
}
