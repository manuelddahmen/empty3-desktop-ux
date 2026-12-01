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

import javax.swing.*;
import java.awt.*;
import java.util.ResourceBundle;

/**
 * My class description missing
 *
 * @author Manuel Dahmen dathewolf@gmail.com
 */
public class TexturesDrawEditMapOnObjectPart extends JPanel {
    public TexturesDrawEditMapOnObjectPart() {
        initComponents();
    }

    private void initComponents() {
        this.menuBar1 = new JMenuBar();
        this.menu1 = new JMenu();
        this.menuItem3 = new JMenuItem();
        this.menuItem2 = new JMenuItem();
        this.menuItem1 = new JMenuItem();
        this.menuItem4 = new JMenuItem();
        this.tabbedPane1 = new JTabbedPane();

        //======== this ========
        setName("this"); //NON-NLS
        setLayout(new BorderLayout(4, 4));

        //======== menuBar1 ========
        {
            this.menuBar1.setName("menuBar1"); //NON-NLS

            //======== menu1 ========
            {
                this.menu1.setName("menu1"); //NON-NLS

                //---- menuItem3 ----
                this.menuItem3.setName("menuItem3"); //NON-NLS
                this.menu1.add(this.menuItem3);

                //---- menuItem2 ----
                this.menuItem2.setName("menuItem2"); //NON-NLS
                this.menu1.add(this.menuItem2);

                //---- menuItem1 ----
                this.menuItem1.setName("menuItem1"); //NON-NLS
                this.menu1.add(this.menuItem1);

                //---- menuItem4 ----
                this.menuItem4.setName("menuItem4"); //NON-NLS
                this.menu1.add(this.menuItem4);
            }
            this.menuBar1.add(this.menu1);
        }
        add(this.menuBar1, BorderLayout.NORTH);

        //======== tabbedPane1 ========
        {
            this.tabbedPane1.setName("tabbedPane1"); //NON-NLS
        }
        add(this.tabbedPane1, BorderLayout.CENTER);

        initComponentsI18n();
        GuiI18nSettings.registerLanguageListener(this::initComponentsI18n);
    }

    private void initComponentsI18n() {
        ResourceBundle bundle = GuiI18nSettings.getBundle("one.empty3.apps.gui.gui");
        this.menu1.setText(GuiI18nSettings.getString(bundle, "TexturesDrawEditMapOnObjectPart.menu1.text", "Media"));
        this.menuItem3.setText(GuiI18nSettings.getString(bundle, "TexturesDrawEditMapOnObjectPart.menuItem3.text", "Load"));
        this.menuItem2.setText(GuiI18nSettings.getString(bundle, "TexturesDrawEditMapOnObjectPart.menuItem2.text", "Draw"));
        this.menuItem1.setText(GuiI18nSettings.getString(bundle, "TexturesDrawEditMapOnObjectPart.menuItem1.text", "Map"));
        this.menuItem4.setText(GuiI18nSettings.getString(bundle, "TexturesDrawEditMapOnObjectPart.menuItem4.text", "MapTo"));
    }

    private JMenuBar menuBar1;
    private JMenu menu1;
    private JMenuItem menuItem3;
    private JMenuItem menuItem2;
    private JMenuItem menuItem1;
    private JMenuItem menuItem4;
    private JTabbedPane tabbedPane1;
}
