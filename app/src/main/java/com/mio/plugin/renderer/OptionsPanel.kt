package com.bzlzhh.plugin.ngg

import NGGConfigEditor
import android.app.Activity
import android.view.View
import android.widget.*
import com.google.android.material.button.MaterialButton
import com.google.android.material.materialswitch.MaterialSwitch
import com.google.android.material.textview.MaterialTextView

/** Renderer options stored in /sdcard/NGG/config.json. A value of -1 means "use the default". */
fun Activity.fillOptions(box: LinearLayout, enabled: Boolean) {
    box.removeAllViews()

    fun save(key: String, value: Int) {
        NGGConfigEditor.configSetInt(key, value)
        NGGConfigEditor.configSaveToFile()
    }

    fun label(title: String, style: Int) = MaterialTextView(this).apply {
        text = title
        setTextAppearance(style)
        setPadding(0, 24, 0, 8)
    }

    fun choice(title: String, key: String, names: List<String>, values: List<Int>) {
        box.addView(label(title, com.google.android.material.R.style.TextAppearance_Material3_BodyLarge))
        box.addView(Spinner(this).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, names)
            val current = values.indexOf(NGGConfigEditor.configGetInt(key)).coerceAtLeast(0)
            setSelection(current, false)
            isEnabled = enabled
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(p: AdapterView<*>?, v: View?, position: Int, id: Long) {
                    if (values[position] != NGGConfigEditor.configGetInt(key)) save(key, values[position])
                }

                override fun onNothingSelected(p: AdapterView<*>?) {}
            }
        })
    }

    fun toggle(title: String, key: String, default: Boolean = false) {
        box.addView(MaterialSwitch(this).apply {
            text = title
            val stored = NGGConfigEditor.configGetInt(key)
            isChecked = if (stored < 0) default else stored == 1
            isEnabled = enabled
            setOnCheckedChangeListener { _, on -> save(key, if (on) 1 else 0) }
        })
    }

    box.addView(label("Settings", com.google.android.material.R.style.TextAppearance_Material3_TitleLarge))
    choice("OpenGL version", "gl_version",
        listOf("Default", "3.3", "4.0", "4.3", "4.6"), listOf(-1, 33, 40, 43, 46))
    choice("Texture shrink (saves memory, blurrier)", "texture_shrink",
        listOf("Default", "Off", "Halve textures over 512px", "Halve textures over 256px", "Halve all textures"),
        listOf(-1, 0, 2, 3, 1))
    toggle("Ignore GL errors (NoError)", "no_error", true)
    toggle("Avoid 16-bit textures", "avoid_16bit")
    toggle("Disable high precision shaders", "no_highp")
    toggle("Disable depth textures", "no_depthtex")
    toggle("Force texture copy through GLES", "force_es_copy_tex")
    toggle("Log FPS", "show_fps")

    box.addView(MaterialButton(this).apply {
        text = "Reset to defaults"
        isEnabled = enabled
        setOnClickListener {
            listOf("gl_version", "texture_shrink", "no_error", "avoid_16bit", "no_highp",
                "no_depthtex", "force_es_copy_tex", "show_fps")
                .forEach { NGGConfigEditor.configSetInt(it, -1) }
            NGGConfigEditor.configSaveToFile()
            fillOptions(box, enabled)
        }
    })
    box.addView(label(
        if (enabled) "Restart the game to apply changes." else "Allow file access to change settings.",
        com.google.android.material.R.style.TextAppearance_Material3_BodySmall))
}
