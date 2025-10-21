package com.dynex.componentNavigator

import com.intellij.openapi.options.Configurable
import com.intellij.ui.components.JBLabel
import com.intellij.ui.components.JBTextField
import com.intellij.util.ui.FormBuilder
import javax.swing.JComponent
import javax.swing.JPanel

class ComponentNavigatorConfigurable : Configurable {
    private var directoriesField: JBTextField? = null

    override fun getDisplayName(): String = "Component Navigator"

    override fun createComponent(): JComponent {
        val settings = ComponentNavigatorSettings.getInstance()

        directoriesField = JBTextField(settings.componentDirectories, 40)

        return FormBuilder.createFormBuilder()
            .addLabeledComponent(
                JBLabel("Component directories (comma separated):"),
                directoriesField!!,
                1,
                false
            )
            .addComponent(
                JBLabel("<html><i>Example: components/,layouts/,views/,partials/</i></html>")
            )
            .addVerticalGap(15)
            .addComponent(
                JBLabel("<html><b>Usage Examples:</b></html>")
            )
            .addVerticalGap(5)
            .addComponent(
                JBLabel("<html>" +
                        "&lt;header /&gt; → components/header.php or layouts/header.php<br>" +
                        "&lt;nav.menu /&gt; → components/nav/menu.php or layouts/nav/menu.php<br>" +
                        "&lt;footer /&gt; → components/footer.php or layouts/footer.php<br><br>" +
                        "<b>Features:</b><br>" +
                        "• Ctrl+Click to navigate to component file<br>" +
                        "• If file exists in multiple directories, all will be shown<br>" +
                        "• Files in multiple locations are highlighted in red<br>" +
                        "• Nested tags supported with dot notation (nav.menu)</html>")
            )
            .addComponentFillVertically(JPanel(), 0)
            .panel
    }

    override fun isModified(): Boolean {
        val settings = ComponentNavigatorSettings.getInstance()
        return directoriesField?.text != settings.componentDirectories
    }

    override fun apply() {
        val settings = ComponentNavigatorSettings.getInstance()
        directoriesField?.text?.let { settings.componentDirectories = it }
    }

    override fun reset() {
        val settings = ComponentNavigatorSettings.getInstance()
        directoriesField?.text = settings.componentDirectories
    }
}

