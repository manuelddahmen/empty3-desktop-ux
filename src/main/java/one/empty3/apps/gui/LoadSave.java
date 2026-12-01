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

import one.empty3.library.Scene;
import one.empty3.library.core.export.ObjExport;
import one.empty3.library.core.export.STLExport;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;
import java.io.IOException;
import java.util.ResourceBundle;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * My class description missing
 *
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class LoadSave extends JPanel {
    private Main main;
    private DataModel dataModel;
    private File currentDirectory = new File("./");

    public LoadSave() {
        initComponents();
    }

    public DataModel getDataModel() {
        return dataModel;
    }

    private void buttonNewActionPerformed(ActionEvent e) {
        try {
            main.getDataModel().save(null);
        } catch (IOException e1) {
            e1.printStackTrace();
        }
        main.setDataModel(new DataModel());
        reinit(main.getDataModel().getScene());
    }

    public void reinit(Scene scene) {
        main.getREditor().history.clear();
        main.getREditor().init(scene);
    }


    private void buttonLoadActionPerformed(ActionEvent e) {
        JFileChooser jFileChooser = new JFileChooser();
        jFileChooser.setCurrentDirectory(currentDirectory);
        jFileChooser.showDialog(this, "Load");
        File selectedFile = jFileChooser.getSelectedFile();
        if (selectedFile != null) {
            Logger.getAnonymousLogger().log(Level.INFO, "Try to save back");
            try {
                main.getDataModel().save(null);
                Logger.getAnonymousLogger().log(Level.INFO, "Save back");
            } catch (IOException e1) {
                e1.printStackTrace();
            }
            Logger.getAnonymousLogger().log(Level.INFO, "Load file" + selectedFile.toString());

            main.setDataModel(new DataModel(selectedFile));
            currentDirectory = jFileChooser.getCurrentDirectory();
            reinit(main.getDataModel().getScene());

        }
    }

    private void buttonSaveActionPerformed(ActionEvent e) {
        try {
            main.getDataModel().save(null);
            reinit(main.getDataModel().getScene());
        } catch (IOException e1) {
            e1.printStackTrace();
        }
    }

    private void buttonEstlActionPerformed(ActionEvent e) {
        try {
            STLExport.save(new File(main.getDataModel().getNewStlFile()), getDataModel().getScene(), false);
            reinit(main.getDataModel().getScene());
        } catch (IOException e1) {
            e1.printStackTrace();
        }

    }

    private void buttonEobjActionPerformed(ActionEvent e) {
        ObjExport objExport = new ObjExport();
    }

    private void button2ActionPerformed(ActionEvent e) {
    }


    private void initComponents() {
        buttonNew = new JButton();
        scrollPane1 = new JScrollPane();
        tableLatest = new JTable();
        buttonLoad = new JButton();
        button3 = new JButton();
        button4 = new JButton();
        buttonEstl = new JButton();
        buttonEobj = new JButton();

        setLayout(new BorderLayout(6, 6));

        JPanel buttonPanel = new JPanel(new GridLayout(6, 1, 4, 4));

        //---- buttonNew ----
        buttonNew.addActionListener(e -> {
            buttonNewActionPerformed(e);
            buttonNewActionPerformed(e);
        });
        buttonPanel.add(buttonNew);

        //---- buttonLoad ----
        buttonLoad.addActionListener(e -> buttonLoadActionPerformed(e));
        buttonPanel.add(buttonLoad);

        //---- button3 ----
        button3.addActionListener(e -> buttonSaveActionPerformed(e));
        buttonPanel.add(button3);

        //---- button4 ----
        buttonPanel.add(button4);

        //---- buttonEstl ----
        buttonEstl.addActionListener(e -> {
            buttonEstlActionPerformed(e);
            buttonEstlActionPerformed(e);
        });
        buttonPanel.add(buttonEstl);

        //---- buttonEobj ----
        buttonEobj.addActionListener(e -> buttonEobjActionPerformed(e));
        buttonPanel.add(buttonEobj);

        JPanel leftWrapper = new JPanel(new BorderLayout());
        leftWrapper.add(buttonPanel, BorderLayout.NORTH);
        add(leftWrapper, BorderLayout.WEST);

        //======== scrollPane1 ========
        {
            //---- tableLatest ----
            tableLatest.setModel(new DefaultTableModel(
                    new Object[][]{
                            {"Latest"},
                    },
                    new String[]{
                            null
                    }
            ) {
                Class<?>[] columnTypes = new Class<?>[]{
                        String.class
                };

                @Override
                public Class<?> getColumnClass(int columnIndex) {
                    return columnTypes[columnIndex];
                }
            });
            {
                TableColumnModel cm = tableLatest.getColumnModel();
                cm.getColumn(0).setCellEditor(new DefaultCellEditor(
                        new JComboBox<>(new DefaultComboBoxModel<>(new String[]{
                                "Latest"
                        }))));
            }
            scrollPane1.setViewportView(tableLatest);
        }
        add(scrollPane1, BorderLayout.CENTER);

        initComponentsI18n();
        GuiI18nSettings.registerLanguageListener(this::initComponentsI18n);
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle("one.empty3.apps.gui.gui");
        buttonNew.setText(GuiI18nSettings.getString(bundle, "LoadSave.buttonNew.text", "new"));
        buttonLoad.setText(GuiI18nSettings.getString(bundle, "LoadSave.buttonLoad.text", "load"));
        button3.setText(GuiI18nSettings.getString(bundle, "LoadSave.button3.text", "save"));
        button4.setText(GuiI18nSettings.getString(bundle, "LoadSave.button4.text", "save as"));
        buttonEstl.setText(GuiI18nSettings.getString(bundle, "LoadSave.buttonEstl.text", "Export STL"));
        buttonEobj.setText(GuiI18nSettings.getString(bundle, "LoadSave.buttonEobj.text", "Export OBJ"));
    }

    public void setMain(Main main) {
        this.main = main;
    }

    private JButton buttonNew;
    private JScrollPane scrollPane1;
    private JTable tableLatest;
    private JButton buttonLoad;
    private JButton button3;
    private JButton button4;
    private JButton buttonEstl;
    private JButton buttonEobj;
}
