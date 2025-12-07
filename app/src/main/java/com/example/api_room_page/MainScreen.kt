package com.example.api_room_page

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.LazyPagingItems
import coil.compose.AsyncImage
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import coil.compose.rememberAsyncImagePainter
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.api_room_page.data.local.ProductEntity
import com.example.api_room_page.viewmodel.ProductViewModel

@Composable
fun MainScreen(modifier: Modifier= Modifier, viewModel: ProductViewModel = hiltViewModel()) {
    val products = viewModel.productsFlow.collectAsLazyPagingItems()
    ProductList(modifier = modifier, products = products)
}

@Composable
fun ProductList(modifier: Modifier,products: LazyPagingItems<ProductEntity>) {
    Box(modifier = modifier.fillMaxSize()) {
        LazyColumn(modifier = modifier.fillMaxSize(), contentPadding = PaddingValues(8.dp)) {
            items(products.itemCount) { index ->
                val item = products[index]
                if (item != null) {
                    ProductRow(item)
                }
            }

            when (products.loadState.append) {
                is LoadState.Loading -> item {
                    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(modifier = Modifier.padding(16.dp))
                    }
                }
                is LoadState.Error -> item {
                    Text("Error while loading more")
                }
                else -> {}
            }
        }

        when (products.loadState.refresh) {
            is LoadState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is LoadState.Error -> {
                val e = products.loadState.refresh as LoadState.Error
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Error: ${e.error.localizedMessage}")
                }
            }
            else -> {}
        }
    }
}

@Composable
fun ProductRow(product: ProductEntity) {
    val context = LocalContext.current

    Surface(modifier = Modifier
        .fillMaxWidth()
        .padding(4.dp), tonalElevation = 2.dp) {
        Row(modifier = Modifier.padding(8.dp)) {
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(product.thumbnail)
                    .allowHardware(false)
                    .diskCachePolicy(CachePolicy.ENABLED)
                    .memoryCachePolicy(CachePolicy.ENABLED)
                    .crossfade(true)
                    .build(),
                contentDescription = null,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(8.dp))
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(text = product.title, style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = "₹ ${product.price}", style = MaterialTheme.typography.titleSmall)
            }
        }
    }
}
