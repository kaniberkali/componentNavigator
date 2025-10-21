package com.dynex.componentNavigator

import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.components.PersistentStateComponent
import com.intellij.openapi.components.State
import com.intellij.openapi.components.Storage
import com.intellij.util.xmlb.XmlSerializerUtil

@State(
    name = "ComponentNavigatorSettings",
    storages = [Storage("ComponentNavigatorSettings.xml")]
)
class ComponentNavigatorSettings : PersistentStateComponent<ComponentNavigatorSettings> {

    var componentDirectories: String = "components/,layouts/"

    companion object {
        fun getInstance(): ComponentNavigatorSettings {
            return ApplicationManager.getApplication()
                .getService(ComponentNavigatorSettings::class.java)
        }
    }

    override fun getState(): ComponentNavigatorSettings = this

    override fun loadState(state: ComponentNavigatorSettings) {
        XmlSerializerUtil.copyBean(state, this)
    }

    fun getDirectoriesArray(): List<String> {
        return componentDirectories
            .split(",")
            .map { it.trim().removePrefix("/").removeSuffix("/") }
            .filter { it.isNotEmpty() }
    }
}

