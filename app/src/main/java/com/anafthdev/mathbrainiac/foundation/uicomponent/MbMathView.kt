package com.anafthdev.mathbrainiac.foundation.uicomponent

import android.annotation.SuppressLint
import android.view.View
import android.view.ViewGroup
import android.webkit.ConsoleMessage
import android.webkit.JavascriptInterface
import android.webkit.WebChromeClient
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.viewinterop.AndroidView
import com.anafthdev.mathbrainiac.foundation.theme.MbTheme
import timber.log.Timber

@SuppressLint("SetJavaScriptEnabled", "ClickableViewAccessibility")
@Composable
fun MbMathView(
	modifier: Modifier = Modifier,
	textAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
	containerColor: Color = MbTheme.colorScheme.primaryContainer,
	state: MbMathState = rememberMbMathState()
) {
	val client = remember { WebViewClient() }
	val chromeClient = remember {
		object : WebChromeClient() {
			override fun onConsoleMessage(consoleMessage: ConsoleMessage?): Boolean {
				consoleMessage?.let {
					Timber.d("--------------------------------------------------------")
					Timber.d("Render update for formula: \"${state.formula}\"")
					Timber.d("KaTeX - JavaScript Log: ${it.message()} -- line ${it.lineNumber()} of ${it.sourceId()}")
					Timber.d("--------------------------------------------------------")
				}

				return true
			}
		}
	}

	AndroidView(
		factory = { ctx ->
			WebView(ctx).apply {
				layoutParams = ViewGroup.LayoutParams(
					ViewGroup.LayoutParams.MATCH_PARENT,
					ViewGroup.LayoutParams.MATCH_PARENT
				)

				webViewClient = client
				webChromeClient = chromeClient

				settings.apply {
					javaScriptEnabled = true
					loadWithOverviewMode = true
					useWideViewPort = true
					setSupportZoom(false)
				}

				setLayerType(View.LAYER_TYPE_HARDWARE, null)

				addJavascriptInterface(object : Any() {
					@JavascriptInterface
					fun onKaTeXLoaded() {
						state.onKaTeXLoaded()
					}
				}, "Android")

				addJavascriptInterface(
					LatexRenderCompleteCallback(state.onRenderComplete, state::onFontSizeChanged),
					"MbMathView"
				)

				// Disable text selection and interaction
				setOnTouchListener { _, _ -> true }

				// Load initial HTML
				loadDataWithBaseURL(
					"file:///android_asset/",
					MbMathHelper.buildHtml(state.formula, state.textSize, textAlignment, state.displayMode, state.argbToHex()),
					"text/html",
					"UTF-8",
					null
				)
			}
		},
		update = { webView ->
			Timber.d("Current formula: ${state.formula}")

			webView.evaluateJavascript("updateFormula(\"\\\\textcolor{${state.argbToHex()}}{${state.formula.replace("\\", "\\\\").replace("'", "\\'")}}\")", null)
			webView.evaluateJavascript("setKatexFontSize(${state.textSize})", null)
			webView.setBackgroundColor(containerColor.toArgb())
		},
		modifier = modifier
	)
}

@Composable
fun rememberMbMathState(
	initialFormula: String = "",
	initialTextSize: String = "96px",
	initialDisplayMode: Boolean = false,
	initialColor: Color = MbTheme.colorScheme.textDark,
	onRenderComplete: () -> Unit = {},
	onFontSizeChange: (Float) -> Unit = {},
	onKaTeXLoaded: () -> Unit = {}
): MbMathState {
	return remember {
		MbMathState(initialFormula, initialTextSize, initialColor, initialDisplayMode, onRenderComplete, onFontSizeChange, onKaTeXLoaded)
	}
}

@Stable
class MbMathState(
	initialFormula: String,
	initialTextSize: String,
	initialColor: Color,
	val displayMode: Boolean,
	val onRenderComplete: () -> Unit,
	val onFontSizeChange: (Float) -> Unit,
	val onKaTeXLoaded: () -> Unit = {}
) {

	var formula: String by mutableStateOf(initialFormula)
		private set

	var textSize: String by mutableStateOf(initialTextSize)
		private set

	var argbColor: Int by mutableIntStateOf(initialColor.toArgb())
		private set

	fun updateFormula(formula: String) {
		this.formula = formula
	}

	fun updateTextSize(textSize: String) {
		this.textSize = textSize
	}

	fun updateColor(color: Color) {
		this.argbColor = color.toArgb()
	}

	fun onFontSizeChanged(fontSize: Float) {
		onFontSizeChange(fontSize)
	}

	fun changeKatexFontSize(fontSize: Float) {
		textSize = "${fontSize}px"
	}

	/**
	 * Convert ARGB Int to hex #RRGGBB format
	 */
	fun argbToHex(): String {
		return String.format("#%06X", (0xFFFFFF and argbColor))
	}
}

private class LatexRenderCompleteCallback(
	private val callback: () -> Unit,
	private val onFontSizeChange: (Float) -> Unit
) {
	@JavascriptInterface
	fun onRenderComplete() {
		callback()
	}

	@JavascriptInterface
	fun updateFontSize(fontSize: Float) {
		onFontSizeChange(fontSize)
	}
}

private object MbMathHelper {

	fun buildHtml(
		formula: String,
		textSize: String,
		textAlignment: Alignment.Horizontal,
		displayMode: Boolean,  // Add this parameter
		color: String
	): String {
		return """
        <!DOCTYPE html>
        <html>
        <head>
            <meta name="viewport" content="width=device-width, initial-scale=1.0">
            <script type="text/javascript" async
                src="file:///android_asset/katex/katex.js">
            </script>
			<script>
                document.addEventListener('DOMContentLoaded', function() {
                    Android.onKaTeXLoaded();
                });
            </script>
            <link rel="stylesheet" type="text/css" href="file:///android_asset/katex/katex.css">
            <style>
                body, html {
                    height: 100%;
                    width: 100%;
                    margin: 0;
                    display: flex;
                    justify-content: center;
                    align-items: center;
                    overflow: hidden;
                }
                .container {
                    display: flex;
                    justify-content: ${getCssAlignment(textAlignment)};
                    align-items: center;
                    width: 100%;
                    height: 100%;
                    overflow: hidden;
                    position: relative;
                    font-size: $textSize;
                }
                .katex { font-size: 1em !important; color: $color; }
                .formula {
                    visibility: hidden; /* Start as hidden */
                }
            </style>
        </head>
        <body>
            <div class="container">
                <div class="formula" id="formula"></div>
            </div>
            <script>
                function updateFormula(newFormula) {
					console.log("Rendering formula: " + newFormula);  // Log the formula
                    var formulaElement = document.getElementById('formula');
                    formulaElement.innerHTML = ""; // Clear existing content
                    katex.render(newFormula, formulaElement, {
                        throwOnError: false,
                        displayMode: $displayMode,  // Apply the display mode
                        macros: {
                            "\\displaystyle": ""
                        }
                    });
                    formulaElement.style.visibility = 'visible'; // Show after rendering
                    setTimeout(adjustFontSize, 0); // Use setTimeout to ensure the DOM is updated
                    MbMathView.onRenderComplete(); // Call the Kotlin function
                }

                function adjustFontSize() {
                    var formulaElement = document.getElementById('formula');
                    var parentElement = formulaElement.parentElement;
                    var fontSize = parseFloat(window.getComputedStyle(parentElement).fontSize);
                    formulaElement.style.fontSize = fontSize + 'px'; // Reset font size

    			    while ((formulaElement.scrollWidth > parentElement.clientWidth || formulaElement.scrollHeight > parentElement.clientHeight) && fontSize > 1) {
    			        fontSize *= 0.9;
    			        formulaElement.style.fontSize = fontSize + 'px';
    			    }
    			    // Call the Kotlin function to update the font size
    			    MbMathView.updateFontSize(fontSize);
    			}

                function setKatexFontSize(fontSize) {
                    document.querySelector('.container').style.fontSize = fontSize;
                    adjustFontSize(); // Call adjustFontSize after changing the font size
                }

    			window.onload = function() {
    			    updateFormula("\\textcolor{${color}}{${formula.replace("\\", "\\\\").replace("'", "\\'")}}");
    			};
    			window.onresize = adjustFontSize;
			</script>
        </body>
        </html>
        """.trimIndent()
	}

	private fun getCssAlignment(alignment: Alignment.Horizontal): String {
		return when (alignment) {
			Alignment.Start -> "flex-start"
			Alignment.CenterHorizontally -> "center"
			Alignment.End -> "flex-end"
			else -> "center"
		}
	}
}
