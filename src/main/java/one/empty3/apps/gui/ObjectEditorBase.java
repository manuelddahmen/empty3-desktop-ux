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

import one.empty3.library.*;
import one.empty3.library1.tree.AlgebraicFormulaSyntaxException;
import one.empty3.library1.tree.TreeNodeEvalException;
import one.empty3.libs.Color;

import javax.swing.*;
import javax.swing.event.CaretEvent;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.beans.PropertyChangeEvent;
import java.util.ResourceBundle;
import java.util.logging.Logger;

/**
 * My class description missing
 *
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class ObjectEditorBase extends JPanel implements RepresentableEditor {
    private boolean initValues;
    Representable r = null;

    public ObjectEditorBase(Representable r) {
        super();
        initComponents();
        initValues = false;
        initValues(r);
        setVisible(true);

    }

    public ObjectEditorBase() {
        super();
        initComponents();
        initValues = false;
        setVisible(true);

    }

    public void initValues(Representable representable) {
        if (r != representable || r == null) {
            this.r = representable;
            initValues(r,

                    new JTextField[]{
                            textFieldX, textFieldY, textFieldZ
                    },
                    new JTextField[]{
                            textField00, textField01, textField02,
                            textField10, textField11, textField12,
                            textField20, textField21, textField22},
                    textAreaPoint3D,
                    textAreaMatrix33,
                    new JTextField[]{
                            textFieldScaleX, textFieldScaleY, textFieldScaleZ
                    }
            );
            initValues = true;
        }
        Logger.getAnonymousLogger().info("initValues : " + r.toString());
    }

    private void initValues(Representable r, JTextField[] point3d, JTextField[] jTextFieldMatrix, JTextArea textAreaPoint3D,
                            JTextArea textAreaMatrix33,
                            JTextField[] jTextFieldsScale) {
        if (r != null) {
            Rotation rotation = r.getRotation().getElem();
            if (rotation != null) {
                Point3D centreRot = rotation.getCentreRot().getElem();
                if (centreRot != null) {
                    Matrix33 rot = rotation.getRot().getElem();
                    Point3D scale = new Point3D(0., 0., 0.);
                    if (rot != null && scale != null) {
                        textAreaMatrix33.setText(rot.toString());
                        try {
                            for (int i = 0; i < 3; i++)
                                point3d[i].setText(
                                        "" + centreRot.get(i));
                            for (int i = 0; i < 9; i++)
                                jTextFieldMatrix[i].setText(String.valueOf(rot.get((i / 3), (i % 3))));
                            textAreaPoint3D.setText("" + centreRot.toString());
                            for (int i = 0; i < 3; i++)
                                jTextFieldsScale[i].setText("" + scale.get(i));
                        } catch (NullPointerException ex) {
                            ex.printStackTrace();
                        }
                    }
                }
            }
        }

    }

    private void saveValues(Representable r, JTextField[] point3d, JTextField[] jTextFieldMatrix, JTextArea textAreaPoint3D,
                            JTextArea textAreaMatrix33,
                            JTextField[] jTextFieldsScale) {
        Point3D centreRot = new Point3D();
        Matrix33 rot = new Matrix33();
        Point3D scale = new Point3D();
        for (int i = 0; i < 3; i++) {
            centreRot.set(i, Double.parseDouble(point3d[i].getText()));
        }
        for (int i = 0; i < 9; i++)
            rot.set((i / 3), (i % 3), Double.parseDouble(jTextFieldMatrix[i].getText() == "" ? "0.0" : jTextFieldMatrix[i].getText()));
        textAreaPoint3D.setText("" + centreRot.toString());
        textAreaMatrix33.setText(rot.toString());
        for (int i = 0; i < 3; i++)
            scale.set(i, Double.parseDouble(jTextFieldsScale[i].getText()));

        r.getRotation().setElem(new Rotation(rot, centreRot));
    }

    private void textFieldXYZActionPerformed(ActionEvent e) {
    }

    private void buttonOK1ActionPerformed(ActionEvent e) {
    }

    private void textFieldZActionPerformed(ActionEvent e) {
    }

    private void okButtonActionPerformed(ActionEvent e) {
        saveValues(r);
        initValues(r);
        Logger.getAnonymousLogger().info("save then load " + r.getClass().getName());

    }

    private void changeText(JTextField f, String text) {

        Runnable doHighlight = new Runnable() {
            @Override
            public void run() {
                f.setText(text);
            }
        };
        SwingUtilities.invokeLater(doHighlight);
    }

    public Matrix33 loadMatrix(Matrix33 m, JTextField[] strings, JTextArea text) throws AlgebraicFormulaSyntaxException, TreeNodeEvalException {
        for (int i = 0; i < strings.length; i++) {
            m.set(i / 3, i % 3, ((double) Double.parseDouble(strings[i].getText())));

            changeText(strings[i], "" + m.get(i / 3, i % 3));
            text.setText(m.toString());
        }
        return m;
    }

    private void textAreaMatrix33CaretUpdate(CaretEvent e) {
    }

    private void saveValues(Representable r) {
        if (initValues) {
            saveValues(r,

                    new JTextField[]{
                            textFieldX, textFieldY, textFieldZ
                    },
                    new JTextField[]{
                            textField00, textField01, textField02,
                            textField10, textField11, textField12,
                            textField20, textField21, textField22},
                    textAreaPoint3D,
                    textAreaMatrix33,
                    new JTextField[]{
                            textFieldScaleX, textFieldScaleY, textFieldScaleZ
                    }
            );
        }

    }


    private void textArea1Matrix33CaretUpdate(CaretEvent e) {
    }

    private void textFieldsMatrixActionPerformed(ActionEvent e) {

    }

    private void textAreaPoint3DPropertyChange(PropertyChangeEvent e) {
    }

    private void button1ActionPerformed(ActionEvent e) {
    }

    private void buttonOkActionPerformed(ActionEvent e) {
        saveValues(r);
        initValues(r);
    }


    private void initComponents() {
        this.dialogPane = new JPanel();
        this.contentPanel = new JPanel();
        this.layeredPane1 = new JLayeredPane();
        this.labelClass = new JLabel();
        this.scrollPane2 = new JScrollPane();
        this.scrollPane1 = new JScrollPane();
        this.textAreaPoint3D = new JTextArea(new Point3D().toString());
        this.label2 = new JLabel();
        this.textFieldX = new JTextField();
        this.label3 = new JLabel();
        this.textFieldY = new JTextField();
        this.label4 = new JLabel();
        this.textFieldZ = new JTextField();
        this.label1 = new JLabel();
        this.scrollPane3 = new JScrollPane();
        this.textAreaMatrix33 = new JTextArea();
        this.textField00 = new JTextField();
        this.textField01 = new JTextField();
        this.textField02 = new JTextField();
        this.textField10 = new JTextField();
        this.textField11 = new JTextField();
        this.textField12 = new JTextField();
        this.textField20 = new JTextField();
        this.textField21 = new JTextField();
        this.textField22 = new JTextField();
        this.label5 = new JLabel();
        this.textFieldScaleX = new JTextField();
        this.textFieldScaleY = new JTextField();
        this.textFieldScaleZ = new JTextField();
        this.button1 = new JButton();

        //======== this ========
        setName("this"); //NON-NLS
        setLayout(new BorderLayout());

        //======== dialogPane ========
        {
            this.dialogPane.setName("dialogPane"); //NON-NLS
            this.dialogPane.setLayout(new BorderLayout());

            //======== contentPanel ========
            {
                this.contentPanel.setName("contentPanel"); //NON-NLS
                this.contentPanel.setLayout(new GridBagLayout());

                //======== layeredPane1 ========
                {
                    this.layeredPane1.setAlignmentX(0.0F);
                    this.layeredPane1.setAlignmentY(0.0F);
                    this.layeredPane1.setName("layeredPane1"); //NON-NLS
                }
                this.contentPanel.add(this.layeredPane1, new GridBagConstraints(0, 0, 1, 1, 0.0, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                //---- labelClass ----
                this.labelClass.setForeground(Color.white);
                this.labelClass.setBackground(new Color(Lumiere.getIntFromInts(51, 51, 255)));
                this.labelClass.setOpaque(true);
                this.labelClass.setFont(new Font("Tahoma", Font.BOLD, 12)); //NON-NLS
                this.labelClass.setHorizontalAlignment(SwingConstants.CENTER);
                this.labelClass.setName("labelClass"); //NON-NLS
                this.contentPanel.add(this.labelClass, new GridBagConstraints(0, 1, 3, 1, 1.0, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 2, 2, 2), 0, 0));

                //======== scrollPane2 ========
                {
                    this.scrollPane2.setName("scrollPane2"); //NON-NLS

                    //======== scrollPane1 ========
                    {
                        this.scrollPane1.setName("scrollPane1"); //NON-NLS

                        //---- textAreaPoint3D ----
                        this.textAreaPoint3D.setFont(new Font("Tahoma", Font.BOLD, 12)); //NON-NLS
                        this.textAreaPoint3D.setEnabled(false);
                        this.textAreaPoint3D.setName("textAreaPoint3D"); //NON-NLS
                        this.textAreaPoint3D.addPropertyChangeListener(e -> textAreaPoint3DPropertyChange(e));
                        this.scrollPane1.setViewportView(this.textAreaPoint3D);
                    }
                    this.scrollPane2.setViewportView(this.scrollPane1);
                }
                this.contentPanel.add(this.scrollPane2, new GridBagConstraints(0, 2, 3, 1, 1.0, 0.15,
                        GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                //---- label2 & textFieldX ----
                this.label2.setText("X"); //NON-NLS
                this.label2.setLabelFor(this.textFieldX);
                this.label2.setName("label2"); //NON-NLS
                this.textFieldX.setName("textFieldX"); //NON-NLS
                this.textFieldX.addActionListener(e -> textFieldXYZActionPerformed(e));
                JPanel panelX = new JPanel(new BorderLayout(4, 0));
                panelX.add(this.label2, BorderLayout.WEST);
                panelX.add(this.textFieldX, BorderLayout.CENTER);
                this.contentPanel.add(panelX, new GridBagConstraints(0, 3, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                //---- label3 & textFieldY ----
                this.label3.setText("Y"); //NON-NLS
                this.label3.setLabelFor(this.textFieldY);
                this.label3.setName("label3"); //NON-NLS
                this.textFieldY.setName("textFieldY"); //NON-NLS
                this.textFieldY.addActionListener(e -> textFieldXYZActionPerformed(e));
                JPanel panelY = new JPanel(new BorderLayout(4, 0));
                panelY.add(this.label3, BorderLayout.WEST);
                panelY.add(this.textFieldY, BorderLayout.CENTER);
                this.contentPanel.add(panelY, new GridBagConstraints(1, 3, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                //---- label4 & textFieldZ ----
                this.label4.setText("Z"); //NON-NLS
                this.label4.setLabelFor(this.textFieldZ);
                this.label4.setName("label4"); //NON-NLS
                this.textFieldZ.setName("textFieldZ"); //NON-NLS
                this.textFieldZ.addActionListener(e -> textFieldXYZActionPerformed(e));
                JPanel panelZ = new JPanel(new BorderLayout(4, 0));
                panelZ.add(this.label4, BorderLayout.WEST);
                panelZ.add(this.textFieldZ, BorderLayout.CENTER);
                this.contentPanel.add(panelZ, new GridBagConstraints(2, 3, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                //---- label1 ----
                this.label1.setBackground(new Color(Lumiere.getIntFromInts(0, 51, 255)));
                this.label1.setOpaque(true);
                this.label1.setForeground(Color.white);
                this.label1.setHorizontalAlignment(SwingConstants.CENTER);
                this.label1.setName("label1"); //NON-NLS
                this.contentPanel.add(this.label1, new GridBagConstraints(0, 4, 3, 1, 1.0, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 2, 2, 2), 0, 0));

                //======== scrollPane3 ========
                {
                    this.scrollPane3.setName("scrollPane3"); //NON-NLS

                    //---- textAreaMatrix33 ----
                    this.textAreaMatrix33.setRows(3);
                    this.textAreaMatrix33.setEnabled(false);
                    this.textAreaMatrix33.setName("textAreaMatrix33"); //NON-NLS
                    this.scrollPane3.setViewportView(this.textAreaMatrix33);
                }
                this.contentPanel.add(this.scrollPane3, new GridBagConstraints(0, 5, 3, 3, 1.0, 0.35,
                        GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(2, 2, 2, 2), 0, 0));

                //---- textField00..22 ----
                this.textField00.setName("textField00"); //NON-NLS
                this.textField00.addActionListener(e -> textFieldsMatrixActionPerformed(e));
                this.contentPanel.add(this.textField00, new GridBagConstraints(0, 8, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                this.textField01.setName("textField01"); //NON-NLS
                this.textField01.addActionListener(e -> textFieldsMatrixActionPerformed(e));
                this.contentPanel.add(this.textField01, new GridBagConstraints(1, 8, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                this.textField02.setName("textField02"); //NON-NLS
                this.textField02.addActionListener(e -> textFieldsMatrixActionPerformed(e));
                this.contentPanel.add(this.textField02, new GridBagConstraints(2, 8, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                this.textField10.setName("textField10"); //NON-NLS
                this.textField10.addActionListener(e -> textFieldsMatrixActionPerformed(e));
                this.contentPanel.add(this.textField10, new GridBagConstraints(0, 9, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                this.textField11.setName("textField11"); //NON-NLS
                this.textField11.addActionListener(e -> textFieldsMatrixActionPerformed(e));
                this.contentPanel.add(this.textField11, new GridBagConstraints(1, 9, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                this.textField12.setName("textField12"); //NON-NLS
                this.textField12.addActionListener(e -> textFieldsMatrixActionPerformed(e));
                this.contentPanel.add(this.textField12, new GridBagConstraints(2, 9, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                this.textField20.setName("textField20"); //NON-NLS
                this.textField20.addActionListener(e -> textFieldsMatrixActionPerformed(e));
                this.contentPanel.add(this.textField20, new GridBagConstraints(0, 10, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                this.textField21.setName("textField21"); //NON-NLS
                this.textField21.addActionListener(e -> textFieldsMatrixActionPerformed(e));
                this.contentPanel.add(this.textField21, new GridBagConstraints(1, 10, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                this.textField22.setName("textField22"); //NON-NLS
                this.textField22.addActionListener(e -> textFieldsMatrixActionPerformed(e));
                this.contentPanel.add(this.textField22, new GridBagConstraints(2, 10, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                //---- label5 ----
                this.label5.setBackground(new Color(Lumiere.getIntFromInts(0, 51, 255)));
                this.label5.setOpaque(true);
                this.label5.setForeground(Color.white);
                this.label5.setHorizontalAlignment(SwingConstants.CENTER);
                this.label5.setName("label5"); //NON-NLS
                this.contentPanel.add(this.label5, new GridBagConstraints(0, 11, 3, 1, 1.0, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 2, 2, 2), 0, 0));

                //---- textFieldScaleX/Y/Z ----
                this.textFieldScaleX.setName("textFieldScaleX"); //NON-NLS
                this.contentPanel.add(this.textFieldScaleX, new GridBagConstraints(0, 12, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                this.textFieldScaleY.setName("textFieldScaleY"); //NON-NLS
                this.contentPanel.add(this.textFieldScaleY, new GridBagConstraints(1, 12, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                this.textFieldScaleZ.setName("textFieldScaleZ"); //NON-NLS
                this.contentPanel.add(this.textFieldScaleZ, new GridBagConstraints(2, 12, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(2, 2, 2, 2), 0, 0));

                //---- button1 ----
                this.button1.setName("button1"); //NON-NLS
                this.button1.addActionListener(e -> {
                    button1ActionPerformed(e);
                    buttonOkActionPerformed(e);
                });
                this.contentPanel.add(this.button1, new GridBagConstraints(0, 13, 1, 1, 0.33, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 2, 2, 2), 0, 0));
            }
            this.dialogPane.add(this.contentPanel, BorderLayout.CENTER);
        }
        add(this.dialogPane, BorderLayout.CENTER);

        initComponentsI18n();
        GuiI18nSettings.registerLanguageListener(this::initComponentsI18n);
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle("one.empty3.apps.gui.gui");
        this.labelClass.setText(GuiI18nSettings.getString(bundle, "ObjectEditorBase.labelClass.text", "Position"));
        this.label1.setText(GuiI18nSettings.getString(bundle, "ObjectEditorBase.label1.text", "Rotation"));
        this.label5.setText(GuiI18nSettings.getString(bundle, "ObjectEditorBase.label5.text", "Scale"));
        this.button1.setText(GuiI18nSettings.getString(bundle, "ObjectEditorBase.button1.text", "Ok"));
    }

    private JPanel dialogPane;
    private JPanel contentPanel;
    private JLayeredPane layeredPane1;
    private JLabel labelClass;
    private JScrollPane scrollPane2;
    private JScrollPane scrollPane1;
    private JTextArea textAreaPoint3D;
    private JLabel label2;
    private JTextField textFieldX;
    private JLabel label3;
    private JTextField textFieldY;
    private JLabel label4;
    private JTextField textFieldZ;
    private JLabel label1;
    private JScrollPane scrollPane3;
    private JTextArea textAreaMatrix33;
    private JTextField textField00;
    private JTextField textField01;
    private JTextField textField02;
    private JTextField textField10;
    private JTextField textField11;
    private JTextField textField12;
    private JTextField textField20;
    private JTextField textField21;
    private JTextField textField22;
    private JLabel label5;
    private JTextField textFieldScaleX;
    private JTextField textFieldScaleY;
    private JTextField textFieldScaleZ;
    private JButton button1;
}
