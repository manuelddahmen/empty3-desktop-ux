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

package one.empty3.apps.feature;


import javax.swing.event.*;

import one.empty3.apps.gui.GuiI18nSettings;
import one.empty3.feature.process.InProcessCode;
import one.empty3.io.ObjectWithProperties;
import one.empty3.io.ProcessFile;

import javax.swing.*;

import one.empty3.library.Point;
import one.empty3.libs.*;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;

import java.util.ResourceBundle;
import java.util.function.Consumer;

/**
 * My class description missing
 *
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class DialogMultFrames extends JDialog {
    private static final String BUNDLE_NAME = "one.empty3.library.core.testing.Bundle";
    private final ClassSchemaBuilder owner;
    private ProcessFile classInstance;
    private ClassSchemaBuilder.DiagramElement current = null;
    List<ClassSchemaBuilder.DiagramElement> diagramElements;
    ClassSchemaBuilder.ClassElement currentElement = null;
    private TreeDiagram treeDiagram = null;
    private String currentPropertyName;
    private ObjectWithProperties.ClassTypes classType;
    private InProcessCode code;


    public DialogMultFrames(Window owner) {
        super(owner);
        this.owner = (ClassSchemaBuilder) owner;
        current = ((ClassSchemaBuilder) owner).getSelectedElement();

        initComponents();

        updateForms();
        initComboBox();
    }

    private void updateForms() {

        if (current == null) {
            dispose();
            this.classInstance = null;
        } else {
            this.classInstance = ((ClassSchemaBuilder.ClassElement) current).getInstance();
        }
        ProcessFile pf = classInstance;
        if (pf == null) {
            System.err.println("DialogMultFrames: pf==null ");
            dispose();
            setVisible(false);
            return;
        }
        pack();

    }

    public void initComboBox() {

        if (classInstance != null) {
            List<String> model = new ArrayList<>(classInstance.getProperties()
                    .getPropertyList());

            DefaultComboBoxModel defaultComboBoxModel = new DefaultComboBoxModel();

            defaultComboBoxModel.addAll(model);

            getComboBox1().setModel(defaultComboBoxModel);

            getComboBox1().addActionListener(new ActionListener() {
                @Override
                public void actionPerformed(ActionEvent e) {
                    updateData(e);
                }
            });
        }
        pack();
    }

    private void updateData(ActionEvent e) {
        updateDataField();
    }

    private void updateDataField() {
        Object o = getComboBox1().getSelectedItem();
        if (o instanceof String) {
            String s = (String) o;
            ProcessFile instance = ((ClassSchemaBuilder.ClassElement) current).getInstance();
            ObjectWithProperties.ClassTypes types =
                    ((ClassSchemaBuilder.ClassElement) current).getInstance()
                            .getProperties().getPropertyType(s);
            Object value = instance.getProperties().getProperty(s);
            textFieldName.setText(s);
            textFieldClassname.setText(instance.getClass().getCanonicalName());
            textFieldValue.setText(String.valueOf(value));
            currentPropertyName = s;
            code = classInstance.getCode();
            this.classType = types;
        } else {
            System.err.println("Selected item is null or no string :" + o);
        }
        String property = (String) (comboBox1.getSelectedItem());

        pack();
    }

    private void applyChanges(ActionEvent e) {
        if (classInstance != null && getClassType() != null) {
            JTextField textFieldValue1 = getTextFieldValue();
            String text = textFieldValue1.getText();

            if (text != null && text.length() > 0) {

                Object o = text;

                switch (classType) {
                    case AtomicInt:
                        o = Integer.parseInt(text);
                        break;
                    case AtomicBoolean:
                        o = Boolean.parseBoolean(text);
                        break;

                    case String:
                        o = text;
                        break;
                    case AtomicChar:
                        Character c = text.charAt(0);
                        o = c;
                        break;

                    case AtomicDouble:
                        o = Double.parseDouble(text);
                        break;
                    default:
                        throw new IllegalStateException("Unexpected value: " + classType);
                }
                classInstance.getProperties()
                        .updateProperty(currentPropertyName, o);
            }
        }

        pack();
    }

    private ObjectWithProperties.ClassTypes getClassType() {
        return classType;
    }

    public JPanel getDialogPane() {
        return dialogPane;
    }

    public JPanel getContentPanel() {
        return contentPanel;
    }

    public JComboBox getComboBox1() {
        return comboBox1;
    }

    public JButton getButtonUpdate() {
        return buttonUpdate;
    }

    public JButton getButtonApply() {
        return buttonApply;
    }

    public JTextField getTextFieldValue() {
        return textFieldValue;
    }

    public JPanel getButtonBar() {
        return buttonBar;
    }

    public JButton getOkButton() {
        return okButton;
    }

    public JButton getCancelButton() {
        return cancelButton;
    }

    public JLabel getLabelName() {
        return labelName;
    }

    public JTextField getTextFieldName() {
        return textFieldName;
    }

    public JLabel getLabelVakue() {
        return labelVakue;
    }

    public JLabel getLabelClassProperties() {
        return labelClassProperties;
    }

    public JLabel getLabelClassname() {
        return labelClassname;
    }

    public JTextField getTextFieldClassname() {
        return textFieldClassname;
    }

    private void comboBox1(ActionEvent e) {
        updateForms();
    }

    public JScrollPane getScrollPane1() {
        return scrollPane1;
    }

    public JTextArea getTextAreaCodeEditorSimple() {
        return textAreaCodeEditorSimple;
    }

    private void textAreaCodeEditorSimpleCaretUpdate(CaretEvent e) {
        code = classInstance.getCode();
        classInstance.getProperties().getPropertyList().forEach(new Consumer<String>() {
            @Override
            public void accept(String s) {
                String codeNew = "\n" + s + "=" + classInstance.getProperties().getProperty(s) + "\n";
                if (textAreaCodeEditorSimple.getText().contains(s)) {
                    String text = textAreaCodeEditorSimple.getText();
                    int start = text.indexOf(s);
                    int end = text.indexOf(s, start);
                    String textMod = text.substring(0, start)
                            + codeNew + text.substring(end, -1);
                    textAreaCodeEditorSimple.setText(textMod);
                } else {
                    textAreaCodeEditorSimple.setText(textAreaCodeEditorSimple.getText()
                            + codeNew);
                }
                code.newVersion(textAreaCodeEditorSimple.getText());

            }
        });

    }

    private JPanel dialogPane;
    private JPanel contentPanel;
    private JLabel labelClassProperties;
    private JComboBox comboBox1;
    private JScrollPane scrollPane1;
    private JTextArea textAreaCodeEditorSimple;
    private JLabel labelName;
    private JTextField textFieldName;
    private JButton buttonUpdate;
    private JLabel labelVakue;
    private JTextField textFieldValue;
    private JButton buttonApply;
    private JLabel labelClassname;
    private JTextField textFieldClassname;
    private JPanel buttonBar;
    private JButton okButton;
    private JButton cancelButton;

    private void initComponents() {
        dialogPane = new JPanel();
        contentPanel = new JPanel();
        labelClassProperties = new JLabel();
        comboBox1 = new JComboBox();
        scrollPane1 = new JScrollPane();
        textAreaCodeEditorSimple = new JTextArea();
        labelName = new JLabel();
        textFieldName = new JTextField();
        buttonUpdate = new JButton();
        labelVakue = new JLabel();
        textFieldValue = new JTextField();
        buttonApply = new JButton();
        labelClassname = new JLabel();
        textFieldClassname = new JTextField();
        buttonBar = new JPanel();
        okButton = new JButton();
        cancelButton = new JButton();

        //======== this ========
        setAlwaysOnTop(true);
        var contentPane = getContentPane();
        contentPane.setLayout(new BorderLayout());

        //======== dialogPane ========
        {
            dialogPane.setLayout(new BorderLayout());
            dialogPane.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            //======== contentPanel ========
            {
                contentPanel.setLayout(new GridBagLayout());

                //---- labelClassProperties ----
                contentPanel.add(labelClassProperties, new GridBagConstraints(0, 0, 1, 1, 0.0, 0.0,
                        GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

                //---- comboBox1 ----
                comboBox1.addActionListener(e -> comboBox1(e));
                contentPanel.add(comboBox1, new GridBagConstraints(2, 0, 1, 1, 1.0, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

                //======== scrollPane1 ========
                {
                    //---- textAreaCodeEditorSimple ----
                    textAreaCodeEditorSimple.addCaretListener(e -> textAreaCodeEditorSimpleCaretUpdate(e));
                    scrollPane1.setViewportView(textAreaCodeEditorSimple);
                }
                contentPanel.add(scrollPane1, new GridBagConstraints(3, 0, 2, 8, 1.0, 1.0,
                        GridBagConstraints.CENTER, GridBagConstraints.BOTH, new Insets(4, 4, 4, 4), 0, 0));

                //---- labelName ----
                contentPanel.add(labelName, new GridBagConstraints(0, 1, 1, 1, 0.0, 0.0,
                        GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));
                contentPanel.add(textFieldName, new GridBagConstraints(1, 1, 1, 1, 1.0, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

                //---- buttonUpdate ----
                buttonUpdate.addActionListener(e -> updateData(e));
                contentPanel.add(buttonUpdate, new GridBagConstraints(2, 1, 1, 1, 0.0, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

                //---- labelVakue ----
                contentPanel.add(labelVakue, new GridBagConstraints(0, 2, 1, 1, 0.0, 0.0,
                        GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));
                contentPanel.add(textFieldValue, new GridBagConstraints(1, 2, 1, 1, 1.0, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

                //---- buttonApply ----
                buttonApply.addActionListener(e -> applyChanges(e));
                contentPanel.add(buttonApply, new GridBagConstraints(2, 2, 1, 1, 0.0, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));

                //---- labelClassname ----
                contentPanel.add(labelClassname, new GridBagConstraints(0, 3, 1, 1, 0.0, 0.0,
                        GridBagConstraints.WEST, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));
                contentPanel.add(textFieldClassname, new GridBagConstraints(1, 3, 2, 1, 1.0, 0.0,
                        GridBagConstraints.CENTER, GridBagConstraints.HORIZONTAL, new Insets(4, 4, 4, 4), 0, 0));
            }
            dialogPane.add(contentPanel, BorderLayout.CENTER);

            //======== buttonBar ========
            {
                buttonBar.setLayout(new FlowLayout(FlowLayout.RIGHT));
                buttonBar.add(okButton);
                buttonBar.add(cancelButton);
            }
            dialogPane.add(buttonBar, BorderLayout.SOUTH);
        }
        contentPane.add(dialogPane, BorderLayout.CENTER);

        initComponentsI18n();
        GuiI18nSettings.attachSettingsMenu(this, this::initComponentsI18n);

        pack();
        setLocationRelativeTo(getOwner());
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle(BUNDLE_NAME);
        setTitle(GuiI18nSettings.getString(bundle, "DialogMultFrames.this.title", "Class Properties"));
        labelClassProperties.setText(GuiI18nSettings.getString(bundle, "DialogMultFrames.labelClassProperties.text", "Class properties"));
        labelName.setText(GuiI18nSettings.getString(bundle, "DialogMultFrames.labelName.text", "Name"));
        buttonUpdate.setText(GuiI18nSettings.getString(bundle, "DialogMultFrames.buttonUpdate.text", "Update"));
        labelVakue.setText(GuiI18nSettings.getString(bundle, "DialogMultFrames.labelVakue.text", "Value"));
        buttonApply.setText(GuiI18nSettings.getString(bundle, "DialogMultFrames.buttonApply.text", "Apply"));
        labelClassname.setText(GuiI18nSettings.getString(bundle, "DialogMultFrames.labelClassname.text", "Class name"));
        okButton.setText(GuiI18nSettings.getString(bundle, "DialogMultFrames.okButton.text", "OK"));
        cancelButton.setText(GuiI18nSettings.getString(bundle, "DialogMultFrames.cancelButton.text", "Cancel"));
    }
}
