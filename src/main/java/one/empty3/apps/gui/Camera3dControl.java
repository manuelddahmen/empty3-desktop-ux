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

package one.empty3.apps.gui;

import one.empty3.library.Camera;
import one.empty3.library.Matrix33;
import one.empty3.library.Point3D;

import javax.swing.*;
import one.empty3.library.Point;
import one.empty3.libs.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.util.ResourceBundle;

/**
 * Created by manue on 04-07-19.
 */
public class Camera3dControl extends JDialog {
    private static final String BUNDLE_NAME = "one.empty3.apps.gui.gui";

    Camera camera;

    public Camera3dControl(Camera c) {
        super();
        initComponents();
        this.camera = c;
        if (camera == null)
            camera = new Camera();
        initValues();
        setVisible(true);
    }

    public void initValues() {
        RepresentableClassList.setObjectFieldsCamera(
                camera,
                new JTextField[]{
                        textFieldE0, textFieldE1, textFieldE2,
                        textFieldL0, textFieldL1, textFieldL2,
                        textFieldV0, textFieldV1, textFieldV2,
                        textFieldMX0, textFieldMX1, textFieldMX2,
                        textFieldMY0, textFieldMY1, textFieldMY2,
                        textFieldMZ0, textFieldMZ1, textFieldMZ2,
                        textFieldAX, textFieldAY,
                        textFieldR
                }
        );
    }

    public double getD(JTextField f) {
        return Double.parseDouble(f.getText());
    }

    private void okButtonActionPerformed(ActionEvent e) {
        try {
            Camera camera = new Camera();
            camera.setEye(new Point3D(getD(textFieldE0), getD(textFieldE1), getD(textFieldE2)));
            camera.setLookat(new Point3D(getD(textFieldL0), getD(textFieldL1), getD(textFieldL2)));
            camera.setMatrice(new Matrix33(new Double[]{
                    getD(textFieldMX0), getD(textFieldMX1), getD(textFieldMX2),
                    getD(textFieldMY0), getD(textFieldMY1), getD(textFieldMY2),
                    getD(textFieldMZ0), getD(textFieldMZ1), getD(textFieldMZ2)
            }));
            camera.angleXY(getD(textFieldAX), getD(textFieldAY));
            if (radioButtonCOMPMAT.isSelected()) {
                if (textFieldV0.getText().equals("") || textFieldV1.getText().equals("") || textFieldV2.getText().equals("")) {
                    camera.calculerMatrice(new Point3D(getD(textFieldMY0), getD(textFieldMY1), getD(textFieldMY2)));
                } else {
                    camera.calculerMatrice(new Point3D(getD(textFieldV0), getD(textFieldV1), getD(textFieldV2)));
                }
            } else {
                camera.calculerMatrice(new Point3D(getD(textFieldMY0), getD(textFieldMY1), getD(textFieldMY2)));
            }
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        this.dispose();
    }

    private void initComponents() {
        dialogPane = new JPanel();
        contentPanel = new JPanel();
        label1 = new JLabel();
        textFieldE0 = new JTextField();
        textFieldE1 = new JTextField();
        textFieldE2 = new JTextField();
        label2 = new JLabel();
        textFieldL0 = new JTextField();
        textFieldL1 = new JTextField();
        textFieldL2 = new JTextField();
        label3 = new JLabel();
        textFieldV0 = new JTextField();
        textFieldV1 = new JTextField();
        textFieldV2 = new JTextField();
        label4 = new JLabel();
        textFieldAX = new JTextField();
        textFieldAY = new JTextField();
        label5 = new JLabel();
        textFieldR = new JTextField();
        label6 = new JLabel();
        textFieldMX0 = new JTextField();
        textFieldMX1 = new JTextField();
        textFieldMX2 = new JTextField();
        label10 = new JLabel();
        textFieldMY0 = new JTextField();
        textFieldMY1 = new JTextField();
        textFieldMY2 = new JTextField();
        label9 = new JLabel();
        textFieldMZ0 = new JTextField();
        textFieldMZ1 = new JTextField();
        textFieldMZ2 = new JTextField();
        label8 = new JLabel();
        radioButtonDEFMAT = new JRadioButton();
        label11 = new JLabel();
        radioButtonCOMPMAT = new JRadioButton();
        buttonBar = new JPanel();
        okButton = new JButton();
        helpButton = new JButton();

        //======== this ========
        Container contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());

        //======== dialogPane ========
        {
            dialogPane.setLayout(new BorderLayout());
            dialogPane.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            //======== contentPanel ========
            {
                contentPanel.setLayout(new GridBagLayout());

                //---- label1 ----
                addRow(contentPanel, 0, label1, textFieldE0, textFieldE1, textFieldE2);
                //---- label2 ----
                addRow(contentPanel, 1, label2, textFieldL0, textFieldL1, textFieldL2);
                //---- label3 ----
                addRow(contentPanel, 2, label3, textFieldV0, textFieldV1, textFieldV2);
                //---- label4 ----
                addRow(contentPanel, 3, label4, textFieldAX, textFieldAY, null);
                //---- label5 ----
                addRow(contentPanel, 4, label5, textFieldR, null, null);
                //---- label6 ----
                addRow(contentPanel, 5, label6, textFieldMX0, textFieldMX1, textFieldMX2);
                //---- label10 ----
                addRow(contentPanel, 6, label10, textFieldMY0, textFieldMY1, textFieldMY2);
                //---- label9 ----
                addRow(contentPanel, 7, label9, textFieldMZ0, textFieldMZ1, textFieldMZ2);

                //---- row 8 ----
                radioButtonDEFMAT.setSelected(true);
                addRow(contentPanel, 8, label8, radioButtonDEFMAT, label11, radioButtonCOMPMAT);
            }
            dialogPane.add(contentPanel, BorderLayout.CENTER);

            //======== buttonBar ========
            {
                buttonBar.setLayout(new FlowLayout(FlowLayout.RIGHT));

                //---- okButton ----
                okButton.addActionListener(e -> okButtonActionPerformed(e));
                buttonBar.add(okButton);

                //---- helpButton ----
                buttonBar.add(helpButton);
            }
            dialogPane.add(buttonBar, BorderLayout.SOUTH);
        }
        contentPane.add(dialogPane, BorderLayout.CENTER);

        //---- buttonGroup1 ----
        ButtonGroup buttonGroup1 = new ButtonGroup();
        buttonGroup1.add(radioButtonDEFMAT);
        buttonGroup1.add(radioButtonCOMPMAT);

        initComponentsI18n();
        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void addRow(JPanel panel, int row, JComponent c0, JComponent c1, JComponent c2, JComponent c3) {
        if (c0 != null) {
            panel.add(c0, new GridBagConstraints(0, row, 1, 1, 0.0, 0.0,
                    GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(3, 3, 3, 3), 0, 0));
        }
        if (c1 != null) {
            panel.add(c1, new GridBagConstraints(1, row, 1, 1, 1.0, 0.0,
                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(3, 3, 3, 3), 0, 0));
        }
        if (c2 != null) {
            panel.add(c2, new GridBagConstraints(2, row, 1, 1, 1.0, 0.0,
                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(3, 3, 3, 3), 0, 0));
        }
        if (c3 != null) {
            panel.add(c3, new GridBagConstraints(3, row, 1, 1, 1.0, 0.0,
                    GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(3, 3, 3, 3), 0, 0));
        }
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "Camera3dControl.this.title", "Camera 3D Control"));
        label1.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.label1.text", "Eye"));
        label2.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.label2.text", "LookAt"));
        label3.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.label3.text", "Vertical (Y)"));
        label4.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.label4.text", "X Y angles"));
        label5.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.label5.text", "ratio moveTo"));
        label6.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.label6.text", "Camera Matrix X"));
        label10.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.label10.text", "Y"));
        label9.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.label9.text", "Z"));
        label8.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.label8.text", "Define Matrix"));
        radioButtonDEFMAT.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.radioButtonDEFMAT.text", "Default"));
        label11.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.label11.text", "Compute Matrix"));
        radioButtonCOMPMAT.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.radioButtonCOMPMAT.text", "Compute"));
        okButton.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.okButton.text", "OK"));
        helpButton.setText(GuiI18nSettings.getString(bundle, "Camera3dControl.helpButton.text", "Help"));
    }

    private JPanel dialogPane;
    private JPanel contentPanel;
    private JLabel label1;
    private JTextField textFieldE0;
    private JTextField textFieldE1;
    private JTextField textFieldE2;
    private JLabel label2;
    private JTextField textFieldL0;
    private JTextField textFieldL1;
    private JTextField textFieldL2;
    private JLabel label3;
    private JTextField textFieldV0;
    private JTextField textFieldV1;
    private JTextField textFieldV2;
    private JLabel label4;
    private JTextField textFieldAX;
    private JTextField textFieldAY;
    private JLabel label5;
    private JTextField textFieldR;
    private JLabel label6;
    private JTextField textFieldMX0;
    private JTextField textFieldMX1;
    private JTextField textFieldMX2;
    private JLabel label10;
    private JTextField textFieldMY0;
    private JTextField textFieldMY1;
    private JTextField textFieldMY2;
    private JLabel label9;
    private JTextField textFieldMZ0;
    private JTextField textFieldMZ1;
    private JTextField textFieldMZ2;
    private JLabel label8;
    private JRadioButton radioButtonDEFMAT;
    private JLabel label11;
    private JRadioButton radioButtonCOMPMAT;
    private JPanel buttonBar;
    private JButton okButton;
    private JButton helpButton;
}
