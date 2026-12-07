package ps.salsa.tvlauncher.ui.weather

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import ps.salsa.tvlauncher.data.weather.WeatherCityCandidate
import ps.salsa.tvlauncher.data.weather.WeatherCitySearchResult
import ps.salsa.tvlauncher.data.weather.WeatherLocalizedStrings
import ps.salsa.tvlauncher.data.weather.WeatherLocationSource
import ps.salsa.tvlauncher.data.weather.WeatherRepository
import ps.salsa.tvlauncher.ui.common.TvTextField
import ps.salsa.tvlauncher.ui.theme.TvAccentGold
import ps.salsa.tvlauncher.ui.theme.TvAccentGoldRadiant
import ps.salsa.tvlauncher.ui.theme.TvTextPrimary
import ps.salsa.tvlauncher.ui.theme.TvTextSecondary

private sealed interface CitySearchUiState {
    data object Idle : CitySearchUiState
    data object Loading : CitySearchUiState
    data class Results(val cities: List<WeatherCityCandidate>) : CitySearchUiState
    data object Empty : CitySearchUiState
    data object Error : CitySearchUiState
}

@Composable
fun WeatherCitySettingsDialog(
    currentCityName: String,
    currentRawCityName: String,
    locationSource: WeatherLocationSource,
    isGpsEnabled: Boolean,
    isLowEndDevice: Boolean,
    effectiveLang: String,
    strings: WeatherLocalizedStrings,
    textFont: FontFamily,
    onToggleGps: (Boolean) -> Unit,
    onSelectAutoLocation: () -> Unit,
    onSelectManualCity: (WeatherCityCandidate) -> Unit,
    onDismiss: () -> Unit
) {
    BackHandler(enabled = true) {
        onDismiss()
    }

    val isManualActive = locationSource == WeatherLocationSource.MANUAL

    var searchQuery by remember { mutableStateOf("") }
    var searchTrigger by remember { mutableIntStateOf(0) }
    var searchState by remember { mutableStateOf<CitySearchUiState>(CitySearchUiState.Idle) }

    val autoFocusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        delay(80L)
        try {
            autoFocusRequester.requestFocus()
        } catch (_: Exception) {}
    }

    LaunchedEffect(searchQuery, searchTrigger, effectiveLang) {
        val trimmed = searchQuery.trim()
        if (trimmed.length < 2) {
            searchState = CitySearchUiState.Idle
            return@LaunchedEffect
        }
        searchState = CitySearchUiState.Loading
        if (searchTrigger == 0) {
            delay(420L)
        }
        when (val result = WeatherRepository.searchCities(trimmed, effectiveLang)) {
            is WeatherCitySearchResult.Success -> {
                searchState = if (result.cities.isEmpty()) {
                    CitySearchUiState.Empty
                } else {
                    CitySearchUiState.Results(result.cities)
                }
            }
            WeatherCitySearchResult.NetworkError -> {
                searchState = CitySearchUiState.Error
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.74f))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onDismiss
            )
            .padding(horizontal = 36.dp, vertical = 22.dp)
            .testTag("weather_city_settings_dialog"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .widthIn(max = 860.dp)
                .then(
                    if (searchState != CitySearchUiState.Idle) {
                        Modifier.fillMaxHeight(0.92f)
                    } else {
                        Modifier
                    }
                )
                .clip(RoundedCornerShape(24.dp))
                .background(Color(0xFF0A1931).copy(alpha = 0.96f))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .padding(horizontal = 24.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // =========================================================
            // HEADER
            // =========================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(TvAccentGold.copy(alpha = 0.22f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = strings.citySettingsTitle,
                            tint = TvAccentGoldRadiant,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text(
                            text = strings.citySettingsTitle,
                            color = TvTextPrimary,
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle
                        )
                        Text(
                            text = "• $currentCityName",
                            color = WeatherSoftBlueText,
                            fontSize = 20.sp,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle
                        )
                    }
                }

                WeatherFocusableGlassCard(
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("weather_city_close_btn"),
                    cornerRadius = 24.dp,
                    isLowEndDevice = isLowEndDevice,
                    onClick = onDismiss
                ) { isFocused ->
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = strings.closeLabel,
                            tint = if (isFocused) TvAccentGoldRadiant else TvTextPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            // =========================================================
            // AUTO-DETECT & GPS ON/OFF TOGGLE ROW (Persisted in DataStore)
            // =========================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                WeatherFocusableGlassCard(
                    modifier = Modifier
                        .weight(1.35f)
                        .heightIn(min = 60.dp)
                        .testTag("weather_city_auto_option"),
                    cornerRadius = 16.dp,
                    isSelected = !isManualActive,
                    isLowEndDevice = isLowEndDevice,
                    focusRequester = autoFocusRequester,
                    onClick = {
                        onSelectAutoLocation()
                        onDismiss()
                    }
                ) { _ ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Sensors,
                            contentDescription = null,
                            tint = Color(0xFF4ADE80),
                            modifier = Modifier.size(24.dp)
                        )
                        Text(
                            text = strings.autoLocationTitle,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle,
                            modifier = Modifier.weight(1f)
                        )
                        if (!isManualActive) {
                            Icon(
                                imageVector = Icons.Default.Check,
                                contentDescription = strings.activeBadge,
                                tint = Color(0xFF4ADE80),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                // GPS ON/OFF Switch Card
                WeatherFocusableGlassCard(
                    modifier = Modifier
                        .weight(0.95f)
                        .heightIn(min = 60.dp)
                        .testTag("weather_gps_toggle_btn"),
                    cornerRadius = 16.dp,
                    isSelected = isGpsEnabled,
                    isLowEndDevice = isLowEndDevice,
                    onClick = { onToggleGps(!isGpsEnabled) }
                ) { _ ->
                    val pillColor by animateColorAsState(
                        targetValue = if (isGpsEnabled) Color(0xFF22C55E) else Color(0xFF64748B),
                        animationSpec = tween(160),
                        label = "gps_pill_color"
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = strings.gpsToggleLabel,
                            color = Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = textFont,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            style = WeatherCleanTextStyle,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(pillColor.copy(alpha = 0.28f))
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isGpsEnabled) strings.gpsOnLabel else strings.gpsOffLabel,
                                color = if (isGpsEnabled) Color(0xFF86EFAC) else Color(0xFFCBD5E1),
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = textFont,
                                style = WeatherCleanTextStyle
                            )
                        }
                    }
                }
            }

            // =========================================================
            // MANUAL CITY SEARCH INPUT
            // =========================================================
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                TvTextField(
                    value = searchQuery,
                    onValueChange = { newValue ->
                        searchQuery = newValue
                        searchTrigger = 0
                    },
                    placeholder = strings.searchCityPlaceholder,
                    leadingIcon = Icons.Default.Search,
                    imeAction = ImeAction.Search,
                    onImeAction = {
                        if (searchQuery.trim().length >= 2) {
                            searchTrigger += 1
                        }
                    },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("weather_city_search_input")
                )

                if (searchQuery.isNotEmpty()) {
                    WeatherFocusableGlassCard(
                        modifier = Modifier
                            .size(52.dp)
                            .testTag("weather_city_clear_btn"),
                        cornerRadius = 14.dp,
                        isLowEndDevice = isLowEndDevice,
                        onClick = {
                            searchQuery = ""
                            searchTrigger = 0
                            searchState = CitySearchUiState.Idle
                        }
                    ) { _ ->
                        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = strings.closeLabel,
                                tint = TvTextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }

                WeatherFocusableGlassCard(
                    modifier = Modifier
                        .height(52.dp)
                        .testTag("weather_city_search_btn"),
                    cornerRadius = 14.dp,
                    isSelected = true,
                    isLowEndDevice = isLowEndDevice,
                    onClick = {
                        if (searchQuery.trim().length >= 2) {
                            searchTrigger += 1
                        }
                    }
                ) { isFocused ->
                    Row(
                        modifier = Modifier
                            .fillMaxHeight()
                            .background(if (isFocused) TvAccentGold else Color(0xFF1D4ED8).copy(alpha = 0.85f))
                            .padding(horizontal = 20.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = strings.searchActionLabel,
                            tint = if (isFocused) Color(0xFF0A1426) else Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = strings.searchActionLabel,
                            color = if (isFocused) Color(0xFF0A1426) else Color.White,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = textFont,
                            maxLines = 1,
                            style = WeatherCleanTextStyle
                        )
                    }
                }
            }

            // =========================================================
            // SEARCH RESULTS
            // =========================================================
            if (searchState != CitySearchUiState.Idle) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    when (val state = searchState) {
                        CitySearchUiState.Loading -> {
                            Row(
                                modifier = Modifier.fillMaxSize(),
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                CircularProgressIndicator(
                                    color = TvAccentGoldRadiant,
                                    strokeWidth = 3.dp,
                                    modifier = Modifier.size(28.dp)
                                )
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = strings.searchingLabel,
                                    color = TvTextPrimary,
                                    fontSize = 20.sp,
                                    fontFamily = textFont,
                                    style = WeatherCleanTextStyle
                                )
                            }
                        }

                        CitySearchUiState.Empty -> {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Search,
                                    contentDescription = null,
                                    tint = TvTextSecondary.copy(alpha = 0.70f),
                                    modifier = Modifier.size(38.dp)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = strings.noCitiesFoundLabel,
                                    color = TvTextSecondary,
                                    fontSize = 20.sp,
                                    fontFamily = textFont,
                                    style = WeatherCleanTextStyle
                                )
                            }
                        }

                        CitySearchUiState.Error -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Color(0xFFFCA5A5),
                                    modifier = Modifier.size(36.dp)
                                )
                                Spacer(modifier = Modifier.height(10.dp))
                                Text(
                                    text = strings.searchErrorLabel,
                                    color = Color(0xFFFECACA),
                                    fontSize = 20.sp,
                                    fontFamily = textFont,
                                    style = WeatherCleanTextStyle
                                )
                                Spacer(modifier = Modifier.height(14.dp))
                                WeatherFocusableGlassCard(
                                    modifier = Modifier
                                        .heightIn(min = 50.dp)
                                        .testTag("weather_city_retry_btn"),
                                    cornerRadius = 14.dp,
                                    isLowEndDevice = isLowEndDevice,
                                    onClick = { searchTrigger += 1 }
                                ) { _ ->
                                    Row(
                                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Refresh,
                                            contentDescription = strings.retryLabel,
                                            tint = TvAccentGoldRadiant,
                                            modifier = Modifier.size(20.dp)
                                        )
                                        Text(
                                            text = strings.retryLabel,
                                            color = Color.White,
                                            fontSize = 20.sp,
                                            fontWeight = FontWeight.Bold,
                                            fontFamily = textFont,
                                            style = WeatherCleanTextStyle
                                        )
                                    }
                                }
                            }
                        }

                        is CitySearchUiState.Results -> {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(vertical = 6.dp, horizontal = 4.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                item {
                                    Text(
                                        text = strings.searchResultsTitle,
                                        color = TvAccentGoldRadiant,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Bold,
                                        fontFamily = textFont,
                                        style = WeatherCleanTextStyle
                                    )
                                }
                                itemsIndexed(
                                    items = state.cities,
                                    key = { idx, city -> "${idx}_${city.rawEnglishName}_${city.latitude}_${city.longitude}" },
                                    contentType = { _, _ -> "weather_city_result" }
                                ) { index, city ->
                                    val isSelected = isManualActive &&
                                        city.rawEnglishName.equals(currentRawCityName, ignoreCase = true)
                                    WeatherCitySearchResultRow(
                                        city = city,
                                        isSelected = isSelected,
                                        isLowEndDevice = isLowEndDevice,
                                        textFont = textFont,
                                        onClick = {
                                            onSelectManualCity(city)
                                            onDismiss()
                                        },
                                        modifier = Modifier.testTag("weather_city_result_$index")
                                    )
                                }
                            }
                        }

                        CitySearchUiState.Idle -> Unit
                    }
                }
            }
        }
    }
}

@Composable
private fun WeatherCitySearchResultRow(
    city: WeatherCityCandidate,
    isSelected: Boolean,
    isLowEndDevice: Boolean,
    textFont: FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val subtitle = listOf(city.adminArea, city.country)
        .filter { it.isNotBlank() }
        .joinToString(" • ")

    WeatherFocusableGlassCard(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 58.dp),
        cornerRadius = 14.dp,
        isSelected = isSelected,
        isLowEndDevice = isLowEndDevice,
        onClick = onClick
    ) { isFocused ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocationOn,
                contentDescription = null,
                tint = if (isFocused) TvAccentGoldRadiant else WeatherSkyCyan,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = if (subtitle.isNotBlank()) "${city.name} — $subtitle" else city.name,
                color = TvTextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = textFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = WeatherCleanTextStyle,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = WeatherSkyCyan,
                    modifier = Modifier.size(22.dp)
                )
            }
        }
    }
}

@Composable
private fun WeatherPopularCityChip(
    city: WeatherCityCandidate,
    isSelected: Boolean,
    isLowEndDevice: Boolean,
    textFont: FontFamily,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    WeatherFocusableGlassCard(
        modifier = modifier.heightIn(min = 56.dp),
        cornerRadius = 14.dp,
        isSelected = isSelected,
        isLowEndDevice = isLowEndDevice,
        onClick = onClick
    ) { _ ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = city.name,
                color = TvTextPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                fontFamily = textFont,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = WeatherCleanTextStyle,
                modifier = Modifier.weight(1f)
            )
            if (isSelected) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = null,
                    tint = WeatherSkyCyan,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}
