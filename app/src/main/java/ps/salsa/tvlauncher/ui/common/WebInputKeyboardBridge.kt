package ps.salsa.tvlauncher.ui.common

import android.content.Context
import android.view.inputmethod.InputMethodManager
import android.webkit.WebView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.delay
import org.json.JSONObject
import ps.salsa.tvlauncher.R
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary
import ps.salsa.tvlauncher.util.LocaleHelper

/**
 * Injects a DOM click/focus listener into non-YouTube WebView pages that detects when the user clicks
 * or focuses an editable text field (`<input>`, `<textarea>`, `contenteditable`, or `role="searchbox"/"textbox"`),
 * stores a reference to that element in `window.__salsaLastEditableElement`, and notifies the native
 * `SalsaWebInputBridge.onEditableInputClicked(...)` so Android TV displays the default soft keyboard immediately.
 */
fun injectWebInputKeyboardShim(webView: WebView?) {
    if (webView == null || isWebViewDestroyed(webView)) return
    val currentUrl = try { webView.url.orEmpty() } catch (_: Exception) { "" }
    if (WebPortalDownloadManager.isYoutubeHost(currentUrl)) return

    val script = """
        (function() {
            if (window.__salsaWebInputKeyboardShimInstalled) return;
            window.__salsaWebInputKeyboardShimInstalled = true;

            function findEditableTarget(node) {
                var el = node;
                var depth = 0;
                while (el && depth < 5) {
                    if (el.nodeType === 1) {
                        var tag = (el.tagName || "").toUpperCase();
                        if (tag === "TEXTAREA" && !el.readOnly && !el.disabled) {
                            return el;
                        }
                        if (el.isContentEditable) {
                            return el;
                        }
                        if (tag === "INPUT") {
                            var type = (el.getAttribute("type") || "text").toLowerCase();
                            var nonTextTypes = ["button", "checkbox", "color", "file", "hidden", "image", "radio", "range", "reset", "submit"];
                            if (nonTextTypes.indexOf(type) === -1 && !el.readOnly && !el.disabled) {
                                return el;
                            }
                        }
                        var role = (el.getAttribute && (el.getAttribute("role") || "")).toLowerCase();
                        if (role === "textbox" || role === "searchbox" || role === "combobox") {
                            var innerInput = el.querySelector && el.querySelector("input, textarea, [contenteditable='true']");
                            return innerInput || el;
                        }
                    }
                    el = el.parentElement;
                    depth++;
                }
                return null;
            }

            function extractElementValue(el) {
                if (!el) return "";
                if (typeof el.value === "string") return el.value;
                if (el.isContentEditable) return el.innerText || el.textContent || "";
                return "";
            }

            function extractElementPlaceholder(el) {
                if (!el || !el.getAttribute) return "";
                return el.getAttribute("placeholder") ||
                       el.getAttribute("aria-label") ||
                       el.getAttribute("title") ||
                       el.getAttribute("name") ||
                       "";
            }

            function extractElementInputType(el) {
                if (!el) return "text";
                var tag = (el.tagName || "").toUpperCase();
                if (tag === "INPUT") {
                    var t = (el.getAttribute("type") || "text").toLowerCase();
                    var actionHint = ((el.getAttribute("enterkeyhint") || "") + " " + (el.getAttribute("name") || "") + " " + (el.getAttribute("placeholder") || "")).toLowerCase();
                    if (t === "search" || actionHint.indexOf("search") !== -1 || actionHint.indexOf("بحث") !== -1 || actionHint.indexOf("query") !== -1 || el.getAttribute("name") === "q") {
                        return "search";
                    }
                    return t;
                }
                var role = (el.getAttribute && (el.getAttribute("role") || "")).toLowerCase();
                if (role === "searchbox") return "search";
                return "text";
            }

            var lastTriggerTime = 0;
            function notifyNativeKeyboard(targetEl) {
                if (window !== window.top) return;
                var now = Date.now();
                if (now - lastTriggerTime < 280) return;
                lastTriggerTime = now;
                window.__salsaLastEditableElement = targetEl;
                try { targetEl.focus(); } catch (e) {}
                if (window.SalsaWebInputBridge && typeof window.SalsaWebInputBridge.postMessage === "function") {
                    window.SalsaWebInputBridge.postMessage(JSON.stringify({
                        value: extractElementValue(targetEl),
                        placeholder: extractElementPlaceholder(targetEl),
                        inputType: extractElementInputType(targetEl)
                    }));
                }
            }

            document.addEventListener("click", function(e) {
                var editable = findEditableTarget(e.target);
                if (editable) {
                    notifyNativeKeyboard(editable);
                }
            }, true);

            document.addEventListener("touchend", function(e) {
                var editable = findEditableTarget(e.target);
                if (editable) {
                    notifyNativeKeyboard(editable);
                }
            }, true);
        })();
    """.trimIndent()

    try {
        webView.evaluateJavascript(script, null)
    } catch (_: Exception) {}
}

/**
 * Writes the user's entered text back into the active/clicked DOM input or search field inside the WebView,
 * fires `input` and `change` events for modern React/Vue/Angular/vanilla web apps, and optionally submits
 * the search/form when the user presses Search/Done on the keyboard.
 */
fun applyTextToActiveWebInput(
    webView: WebView?,
    text: String,
    submitForm: Boolean
) {
    if (webView == null || isWebViewDestroyed(webView)) return
    val currentUrl = try { webView.url.orEmpty() } catch (_: Exception) { "" }
    if (WebPortalDownloadManager.isYoutubeHost(currentUrl)) return

    val quotedText = JSONObject.quote(text)
    val script = """
        (function() {
            try {
                var el = window.__salsaLastEditableElement || document.activeElement;
                if (!el) {
                    el = document.querySelector("input[type='search'], input[name='q'], input[type='text'], textarea, [contenteditable='true']");
                }
                if (!el) return;
                try { el.focus(); } catch (e) {}
                var val = $quotedText;
                if (el.isContentEditable) {
                    el.innerText = val;
                } else {
                    var proto = (el.tagName && el.tagName.toUpperCase() === "TEXTAREA")
                        ? window.HTMLTextAreaElement && window.HTMLTextAreaElement.prototype
                        : window.HTMLInputElement && window.HTMLInputElement.prototype;
                    var nativeSetter = proto && Object.getOwnPropertyDescriptor(proto, "value") && Object.getOwnPropertyDescriptor(proto, "value").set;
                    if (nativeSetter) {
                        nativeSetter.call(el, val);
                    } else {
                        el.value = val;
                    }
                }
                el.dispatchEvent(new Event("input", { bubbles: true }));
                el.dispatchEvent(new Event("change", { bubbles: true }));

                if ($submitForm) {
                    var downEv = new KeyboardEvent("keydown", { key: "Enter", code: "Enter", keyCode: 13, which: 13, bubbles: true, cancelable: true });
                    var pressEv = new KeyboardEvent("keypress", { key: "Enter", code: "Enter", keyCode: 13, which: 13, bubbles: true, cancelable: true });
                    var upEv = new KeyboardEvent("keyup", { key: "Enter", code: "Enter", keyCode: 13, which: 13, bubbles: true, cancelable: true });
                    el.dispatchEvent(downEv);
                    el.dispatchEvent(pressEv);
                    el.dispatchEvent(upEv);
                    if (el.form) {
                        try {
                            if (typeof el.form.requestSubmit === "function") {
                                el.form.requestSubmit();
                            } else {
                                el.form.submit();
                            }
                        } catch (formErr) {}
                    }
                }
            } catch (e) {}
        })();
    """.trimIndent()

    try {
        webView.evaluateJavascript(script, null)
    } catch (_: Exception) {}
}

/**
 * Native Android TV Dialog that immediately focuses a text input and opens the system default IME
 * soft keyboard whenever the user clicks a search box or text field inside a non-YouTube web page.
 */
@Composable
fun WebInputKeyboardDialog(
    initialText: String,
    placeholder: String,
    inputType: String = "text",
    onDismiss: () -> Unit,
    onSubmit: (text: String, triggerEnterSubmit: Boolean) -> Unit
) {
    val context = LocalContext.current
    val dialogConfig = LocalConfiguration.current
    val dialogLayoutDir = LocalLayoutDirection.current
    val dialogView = LocalView.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val inputFocusRequester = remember { FocusRequester() }

    var textFieldValue by remember(initialText) {
        mutableStateOf(
            TextFieldValue(
                text = initialText,
                selection = TextRange(initialText.length)
            )
        )
    }

    val isSearchInput = remember(inputType, placeholder) {
        inputType.equals("search", ignoreCase = true) ||
            placeholder.contains("search", ignoreCase = true) ||
            placeholder.contains("بحث", ignoreCase = true)
    }
    val isPasswordInput = remember(inputType) {
        inputType.equals("password", ignoreCase = true)
    }

    LaunchedEffect(Unit) {
        delay(60L)
        try {
            inputFocusRequester.requestFocus()
            keyboardController?.show()
            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
            imm?.showSoftInput(dialogView, InputMethodManager.SHOW_IMPLICIT)
            @Suppress("DEPRECATION")
            imm?.toggleSoftInput(
                InputMethodManager.SHOW_FORCED,
                InputMethodManager.HIDE_IMPLICIT_ONLY
            )
        } catch (_: Exception) {}
    }

    Dialog(
        onDismissRequest = {
            keyboardController?.hide()
            onDismiss()
        },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        CompositionLocalProvider(
            LocalContext provides context,
            LocalConfiguration provides dialogConfig,
            LocalLayoutDirection provides dialogLayoutDir
        ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFF0E1628),
            shadowElevation = 20.dp,
            modifier = Modifier
                .width(560.dp)
                .padding(16.dp)
        ) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isSearchInput) Icons.Default.Search else Icons.Default.Edit,
                        contentDescription = null,
                        tint = TvAccentGold,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = placeholder.takeIf { it.isNotBlank() }?.let { LocaleHelper.bidiIsolate(it) }
                            ?: stringResource(R.string.wallpaper_search_btn),
                        color = TvTextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Editable Text Box bound to the Android TV Default Soft Keyboard
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF17223B))
                        .padding(horizontal = 16.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (textFieldValue.text.isEmpty()) {
                        Text(
                            text = placeholder.ifBlank { "..." },
                            color = TvTextSecondary.copy(alpha = 0.6f),
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    BasicTextField(
                        value = textFieldValue,
                        onValueChange = { textFieldValue = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = TvTextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(TvAccentGold),
                        visualTransformation = if (isPasswordInput) {
                            PasswordVisualTransformation()
                        } else {
                            VisualTransformation.None
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = when {
                                isPasswordInput -> KeyboardType.Password
                                inputType.equals("email", ignoreCase = true) -> KeyboardType.Email
                                inputType.equals("url", ignoreCase = true) -> KeyboardType.Uri
                                inputType.equals("number", ignoreCase = true) ||
                                    inputType.equals("tel", ignoreCase = true) -> KeyboardType.Number
                                else -> KeyboardType.Text
                            },
                            imeAction = if (isSearchInput) ImeAction.Search else ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onSearch = {
                                keyboardController?.hide()
                                onSubmit(textFieldValue.text, true)
                            },
                            onDone = {
                                keyboardController?.hide()
                                onSubmit(textFieldValue.text, isSearchInput)
                            },
                            onGo = {
                                keyboardController?.hide()
                                onSubmit(textFieldValue.text, true)
                            }
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .focusRequester(inputFocusRequester)
                    )
                }

                // Action Buttons (Search/Done, Clear, Cancel)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (textFieldValue.text.isNotEmpty()) {
                        TvFocusableCard(
                            onClick = {
                                textFieldValue = TextFieldValue("")
                                try {
                                    inputFocusRequester.requestFocus()
                                    keyboardController?.show()
                                } catch (_: Exception) {}
                            },
                            shape = RoundedCornerShape(12.dp),
                            scaleUpRatio = 1.04f,
                            useDefaultBorder = false,
                            modifier = Modifier.height(42.dp)
                        ) { isFocused ->
                            Row(
                                modifier = Modifier
                                    .height(42.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isFocused) Color(0xFFE53935) else Color.White.copy(alpha = 0.08f))
                                    .padding(horizontal = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.salsastore_delete),
                                    color = Color.White,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    TvFocusableCard(
                        onClick = {
                            keyboardController?.hide()
                            onDismiss()
                        },
                        shape = RoundedCornerShape(12.dp),
                        scaleUpRatio = 1.04f,
                        useDefaultBorder = false,
                        modifier = Modifier.height(42.dp)
                    ) { isFocused ->
                        Box(
                            modifier = Modifier
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isFocused) Color.White else Color.White.copy(alpha = 0.08f))
                                .padding(horizontal = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.action_cancel),
                                color = if (isFocused) Color.Black else TvTextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    TvFocusableCard(
                        onClick = {
                            keyboardController?.hide()
                            onSubmit(textFieldValue.text, true)
                        },
                        shape = RoundedCornerShape(12.dp),
                        scaleUpRatio = 1.04f,
                        useDefaultBorder = false,
                        modifier = Modifier.height(42.dp)
                    ) { isFocused ->
                        Row(
                            modifier = Modifier
                                .height(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isFocused) TvAccentGold else TvAccentGold.copy(alpha = 0.22f))
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isSearchInput) Icons.Default.Search else Icons.Default.Check,
                                contentDescription = null,
                                tint = if (isFocused) Color.Black else TvAccentGold,
                                modifier = Modifier.size(17.dp)
                            )
                            Text(
                                text = stringResource(R.string.salsastore_ok),
                                color = if (isFocused) Color.Black else TvTextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
        }
    }
}
