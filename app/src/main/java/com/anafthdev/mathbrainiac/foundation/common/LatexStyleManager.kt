package com.anafthdev.mathbrainiac.foundation.common

import com.anafthdev.mathbrainiac.data.DivisionStyle
import com.anafthdev.mathbrainiac.data.MatrixStyle
import com.anafthdev.mathbrainiac.data.ModuloStyle
import com.anafthdev.mathbrainiac.data.MultiplicationStyle
import com.anafthdev.mathbrainiac.data.repository.SettingPreferenceRepository
import com.anafthdev.mathbrainiac.model.SettingPreference
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

class LatexStyleManager @Inject constructor(
    private val settingPreferenceRepository: SettingPreferenceRepository
) {

    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private val _settingPreference = MutableStateFlow(SettingPreference())
    private val settingPreference: StateFlow<SettingPreference> = _settingPreference

    val multiplicationStyle: MultiplicationStyle
        get() = settingPreference.value.styleMultiplication

    val divisionStyle: DivisionStyle
        get() = settingPreference.value.styleDivision

    val moduloStyle: ModuloStyle
        get() = settingPreference.value.styleModulo

    val matrixStyle: MatrixStyle
        get() = settingPreference.value.styleMatrix

    init {
        scope.launch {
            settingPreferenceRepository.settingPreference.collectLatest { pref ->
                _settingPreference.emit(pref)
            }
        }
    }

    fun getLatexStyleFromOperator(operator: Operator): String {
        return when (operator) {
            Operator.Plus -> "+"
            Operator.Minus -> "-"
            Operator.Multiply -> multiplicationStyle.style
            Operator.Divide -> divisionStyle.style
        }
    }

}
