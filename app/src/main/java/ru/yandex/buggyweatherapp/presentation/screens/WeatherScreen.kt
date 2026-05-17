package ru.yandex.buggyweatherapp.presentation.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import ru.yandex.buggyweatherapp.R
import ru.yandex.buggyweatherapp.domain.model.WeatherData
import ru.yandex.buggyweatherapp.presentation.model.WeatherScreenState
import ru.yandex.buggyweatherapp.presentation.viewmodel.WeatherViewModel
import ru.yandex.buggyweatherapp.utils.WeatherIconMapper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WeatherScreen(
    modifier: Modifier = Modifier,
    viewModel: WeatherViewModel = hiltViewModel(),
) {

    val weatherScreenState by viewModel.weatherScreenState.collectAsState()
    val cityName by viewModel.cityNameState.collectAsState()

    var searchText by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = searchText,
            onValueChange = { searchText = it },
            label = { Text(stringResource(R.string.search_city)) },
            modifier = Modifier.fillMaxWidth(),
            trailingIcon = {
                IconButton(onClick = {

                    viewModel.searchWeatherByCity(searchText)
                }) {
                    Icon(Icons.Default.Search, contentDescription = "Search")
                }
            },
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = {
                viewModel.searchWeatherByCity(searchText)
            })
        )

        Spacer(modifier = Modifier.height(16.dp))


        when (val state = weatherScreenState) {
            is WeatherScreenState.Loading -> {
                Text(stringResource(R.string.loading))
            }
            is WeatherScreenState.Error -> {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(8.dp)
                )
            }
            is WeatherScreenState.Success -> {
                WeatherCard(
                    weather = state.weatherData,
                    cityName = cityName.orEmpty(),
                    onFavoriteClick = { viewModel.toggleFavorite() },
                    onRefreshClick = { viewModel.fetchCurrentLocationWeather() }
                )
            }
        }
    }
}

@Composable
private fun WeatherCard(
    weather: WeatherData,
    cityName: String,
    onFavoriteClick: () -> Unit,
    onRefreshClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = cityName.ifEmpty { weather.cityName },
                    style = MaterialTheme.typography.headlineMedium
                )

                Row {
                    IconButton(onClick = onFavoriteClick) {
                        Icon(
                            imageVector = if (weather.isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorite"
                        )
                    }

                    IconButton(onClick = onRefreshClick) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh"
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))


            Text(
                text = stringResource(R.string.temperature, weather.temperature.toString()),
                style = MaterialTheme.typography.bodyLarge
            )

            Text(
                text = stringResource(R.string.feels_like, weather.feelsLike.toString()),
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = stringResource(R.string.description, weather.description.replaceFirstChar { it.uppercase() }),
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = stringResource(R.string.humidity, weather.humidity.toString()),
                style = MaterialTheme.typography.bodyMedium
            )

            Text(
                text = stringResource(R.string.wind, weather.windSpeed.toString()),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Text(
                    text = stringResource(R.string.sunrise, WeatherIconMapper.formatTimestamp(weather.sunriseTime)),
                    style = MaterialTheme.typography.bodySmall
                )

                Text(
                    text = stringResource(R.string.sunset, WeatherIconMapper.formatTimestamp(weather.sunsetTime)),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onRefreshClick,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Text(stringResource(R.string.refresh_weather))
            }
        }
    }
}