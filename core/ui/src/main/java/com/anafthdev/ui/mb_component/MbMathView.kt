package com.anafthdev.ui.mb_component

import android.annotation.SuppressLint
import android.view.ViewGroup
import android.webkit.JavascriptInterface
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import com.anafthdev.ui.theme.MbTheme

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun MbMathView(
	modifier: Modifier = Modifier,
	containerColor: Color = MbTheme.colorScheme.primaryContainer,
	state: MbMathState = rememberMbMathState()
) {
	val client = remember { WebViewClient() }

	AndroidView(
		factory = { ctx ->
			WebView(ctx).apply {
				layoutParams = ViewGroup.LayoutParams(
					ViewGroup.LayoutParams.MATCH_PARENT,
					ViewGroup.LayoutParams.MATCH_PARENT
				)

				webViewClient = client
				setBackgroundColor(containerColor.toArgb())

				settings.apply {
					javaScriptEnabled = true
					loadWithOverviewMode = true
					useWideViewPort = true
					setSupportZoom(false)
				}

				addJavascriptInterface(LatexRenderCompleteCallback(state.onRenderComplete), "MbMathView")
			}
		},
		update = { webView ->
			webView.loadDataWithBaseURL(
				"file:///android_asset/",
				MbMathHelper.buildHtml(state.formula, state.textSize),
				"text/html",
				"UTF-8",
				null
			)
		},
		modifier = modifier
	)
}

@Composable
fun rememberMbMathState(
	initialFormula: String = "",
	initialTextSize: String = "128px",
	onRenderComplete: () -> Unit = {}
): MbMathState {
	return remember {
		MbMathState(initialFormula, initialTextSize, onRenderComplete)
	}
}

/**
 * @param initialFormula The initial formula to be rendered
 * @param initialTextSize The initial text size in px of the formula
 */
@Stable
class MbMathState(
	initialFormula: String,
	initialTextSize: String,
	val onRenderComplete: () -> Unit
) {

	var formula: String by mutableStateOf(initialFormula)
		private set

	var textSize: String by mutableStateOf(initialTextSize)
		private set

	fun updateFormula(formula: String) {
		this.formula = formula
	}

	fun updateTextSize(textSize: String) {
		this.textSize = textSize
	}

}

private class LatexRenderCompleteCallback(private val callback: () -> Unit) {
	@JavascriptInterface
	fun onRenderComplete() {
		callback()
	}
}


private object MbMathHelper {

	fun buildHtml(formula: String, textSize: String = "128px"): String {
		return """
        <!DOCTYPE html>
        <html>
        <head>
			<meta name="viewport" content="width=device-width, initial-scale=1.0">
            <script type="text/javascript" async
                src="file:///android_asset/math_jax/es5/tex-chtml.js">
            </script>
            <style>
                body, html {
                    height: 100%;
                    width: 100%;
                    margin: 0;
                    display: flex;
                    justify-content: center;
                    align-items: center;
                    font-size: $textSize;
                    overflow: hidden;
                }
                .container {
                    display: flex;
                    justify-content: center;
                    align-items: center;
                    width: 100%;
                    height: 100%;
                    overflow: hidden;
                    position: relative;
                }
                .formula {
                    text-align: center;
                    visibility: hidden; /* Start as hidden */
                }
            </style>
        </head>
        <body>
            <div class="container">
                <div class="formula" id="formula">\[ $formula \]</div>
            </div>
            <script>
                function adjustFontSize() {
                    var formulaElement = document.getElementById('formula');
                    var parentElement = formulaElement.parentElement;
                    var fontSize = parseFloat(window.getComputedStyle(formulaElement).fontSize);
                    while ((formulaElement.scrollWidth > parentElement.clientWidth || formulaElement.scrollHeight > parentElement.clientHeight) && fontSize > 1) {
                        fontSize *= 0.9;
                        formulaElement.style.fontSize = fontSize + 'px';
                    }
                }
                function showFormula() {
                    var formulaElement = document.getElementById('formula');
                    formulaElement.style.visibility = 'visible';
                    MbMathView.onRenderComplete(); // Call the Kotlin function
                }
                window.onload = function() {
                    MathJax.startup.promise.then(() => {
                        adjustFontSize();
                        showFormula();
                    });
                };
                window.onresize = adjustFontSize;
            </script>
        </body>
        </html>
    """.trimIndent()
	}


//	fun buildHtml(formula: String, textSize: String = "128px"): String {
//		return """
//        <!DOCTYPE html>
//        <html>
//        <head>
//            <script type="text/javascript" async
//                src="file:///android_asset/math_jax/es5/tex-chtml.js">
//            </script>
//            <style>
//                body, html {
//                    height: 100%;
//                    margin: 0;
//                    display: flex;
//                    justify-content: center;
//                    align-items: center;
//                    font-size: $textSize;
//                    overflow: hidden;
//                }
//                .container {
//                    display: flex;
//                    justify-content: center;
//                    align-items: center;
//                    width: 100%;
//                    height: 100%;
//                    overflow: hidden;
//                    position: relative;
//                }
//                .formula {
//                    text-align: center;
//                    visibility: hidden; /* Start as hidden */
//                }
//            </style>
//        </head>
//        <body>
//            <div class="container">
//                <div class="formula" id="formula">\[ $formula \]</div>
//            </div>
//            <script>
//                function adjustFontSize() {
//                    var formulaElement = document.getElementById('formula');
//                    var parentElement = formulaElement.parentElement;
//                    var fontSize = parseFloat(window.getComputedStyle(formulaElement).fontSize);
//                    while ((formulaElement.scrollWidth > parentElement.clientWidth || formulaElement.scrollHeight > parentElement.clientHeight) && fontSize > 1) {
//                        fontSize *= 0.9;
//                        formulaElement.style.fontSize = fontSize + 'px';
//                    }
//                }
//                function showFormula() {
//                    var formulaElement = document.getElementById('formula');
//                    formulaElement.style.visibility = 'visible';
//                    Android.onRenderComplete(); // Call the Kotlin function
//                }
//                window.onload = function() {
//                    MathJax.startup.promise.then(() => {
//                        adjustFontSize();
//                        showFormula();
//                    });
//                };
//                window.onresize = adjustFontSize;
//            </script>
//        </body>
//        </html>
//    """.trimIndent()
//	}




}
