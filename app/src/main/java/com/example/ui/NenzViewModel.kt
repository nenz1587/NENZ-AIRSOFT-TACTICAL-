package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.BuyerInfo
import com.example.data.CalcResult
import com.example.data.CalculatorLogic
import com.example.data.CartItemWithProduct
import com.example.data.CatalogData
import com.example.data.Dealer
import com.example.data.DealersData
import com.example.data.InputMode
import com.example.data.NenzApi
import com.example.data.OrderReceipt
import com.example.data.PaymentMethod
import com.example.data.PhRegion
import com.example.data.ProductCategory
import com.example.data.ShippingOption
import com.example.data.VerifyOutcome
import com.example.data.local.NenzRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CatalogUiState(
    val searchQuery: String = "",
    val selectedCategory: ProductCategory? = null,
)

data class CalculatorUiState(
    val bbWeightGrams: Double = 0.32,
    val inputMode: InputMode = InputMode.FPS,
    val fpsValue: Float = 385f,
    val joulesValue: Float = 1.49f,
) {
    val result: CalcResult
        get() = when (inputMode) {
            InputMode.FPS -> CalculatorLogic.computeFromFps(bbWeightGrams, fpsValue.toDouble())
            InputMode.JOULES -> CalculatorLogic.computeFromJoules(bbWeightGrams, joulesValue.toDouble())
        }
}

data class CheckoutUiState(
    val buyer: BuyerInfo = BuyerInfo(),
    val ageConfirmed: Boolean = false,
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null,
    val latestReceipt: OrderReceipt? = null,
)

class NenzViewModel(
    private val repository: NenzRepository,
) : ViewModel() {

    val cartItems: StateFlow<List<CartItemWithProduct>> = repository.cartItems
        .map { entities ->
            entities.mapNotNull { entity ->
                CatalogData.findById(entity.productId)?.let { product ->
                    CartItemWithProduct(product = product, quantity = entity.quantity)
                }
            }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList(),
        )

    val cartCount: StateFlow<Int> = cartItems
        .map { list -> list.sumOf { it.quantity } }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val orderHistory: StateFlow<List<OrderReceipt>> = repository.orderHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _catalogState = MutableStateFlow(CatalogUiState())
    val catalogState: StateFlow<CatalogUiState> = _catalogState.asStateFlow()

    private val _calcState = MutableStateFlow(CalculatorUiState())
    val calcState: StateFlow<CalculatorUiState> = _calcState.asStateFlow()

    private val _selectedRegion = MutableStateFlow(PhRegion.ALL)
    val selectedRegion: StateFlow<PhRegion> = _selectedRegion.asStateFlow()

    private val _dealers = MutableStateFlow(DealersData.dealers)
    val dealers: StateFlow<List<Dealer>> = _dealers.asStateFlow()

    private val _scanInput = MutableStateFlow("")
    val scanInput: StateFlow<String> = _scanInput.asStateFlow()

    private val _verifyOutcome = MutableStateFlow<VerifyOutcome>(VerifyOutcome.Idle)
    val verifyOutcome: StateFlow<VerifyOutcome> = _verifyOutcome.asStateFlow()

    private val _shippingOption = MutableStateFlow(ShippingOption.METRO_MANILA)
    val shippingOption: StateFlow<ShippingOption> = _shippingOption.asStateFlow()

    private val _paymentMethod = MutableStateFlow(PaymentMethod.GCASH)
    val paymentMethod: StateFlow<PaymentMethod> = _paymentMethod.asStateFlow()

    private val _checkoutState = MutableStateFlow(CheckoutUiState())
    val checkoutState: StateFlow<CheckoutUiState> = _checkoutState.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // --- Catalog ---
    fun onSearchQueryChange(query: String) {
        _catalogState.update { it.copy(searchQuery = query) }
    }

    fun onCategorySelected(category: ProductCategory?) {
        _catalogState.update { it.copy(selectedCategory = category) }
    }

    // --- Cart ---
    fun addToCart(productId: String, qty: Int = 1) {
        val product = CatalogData.findById(productId) ?: return
        viewModelScope.launch {
            repository.addToCart(productId, qty)
            _snackbarMessage.value = "Added $qty× ${product.shortName} to cart"
        }
    }

    fun setCartQuantity(productId: String, qty: Int) {
        viewModelScope.launch {
            repository.setQuantity(productId, qty)
        }
    }

    fun removeFromCart(productId: String) {
        viewModelScope.launch {
            repository.removeFromCart(productId)
        }
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    // --- Calculator ---
    fun selectBbWeight(weightGrams: Double) {
        _calcState.update { state ->
            // Sync slider gracefully when switching weight
            state.copy(bbWeightGrams = weightGrams)
        }
    }

    fun selectInputMode(mode: InputMode) {
        _calcState.update { state ->
            val currentResult = state.result
            state.copy(
                inputMode = mode,
                fpsValue = currentResult.fps.toFloat().coerceIn(150f, 600f),
                joulesValue = currentResult.joules.toFloat().coerceIn(0.4f, 3.4f),
            )
        }
    }

    fun updateFps(fps: Float) {
        _calcState.update { it.copy(fpsValue = fps) }
    }

    fun updateJoules(joules: Float) {
        _calcState.update { it.copy(joulesValue = joules) }
    }

    // --- Scanner / Batch Verifier ---
    fun updateScanInput(value: String) {
        _scanInput.value = value
    }

    fun verifyBatchCode(code: String = _scanInput.value) {
        val cleaned = code.trim()
        if (cleaned.isEmpty()) return
        _scanInput.value = cleaned
        _verifyOutcome.value = VerifyOutcome.Loading
        viewModelScope.launch {
            _verifyOutcome.value = NenzApi.verifyBatch(cleaned)
        }
    }

    fun resetVerification() {
        _verifyOutcome.value = VerifyOutcome.Idle
        _scanInput.value = ""
    }

    // --- Dealers ---
    fun selectDealerRegion(region: PhRegion) {
        _selectedRegion.value = region
        viewModelScope.launch {
            _dealers.value = NenzApi.fetchDealers(region)
        }
    }

    // --- Shipping & Checkout ---
    fun selectShipping(option: ShippingOption) {
        _shippingOption.value = option
    }

    fun selectPayment(method: PaymentMethod) {
        _paymentMethod.value = method
    }

    fun updateBuyer(transform: (BuyerInfo) -> BuyerInfo) {
        _checkoutState.update { it.copy(buyer = transform(it.buyer), errorMessage = null) }
    }

    fun setAgeConfirmed(confirmed: Boolean) {
        _checkoutState.update { it.copy(ageConfirmed = confirmed, errorMessage = null) }
    }

    fun clearLatestReceipt() {
        _checkoutState.update { it.copy(latestReceipt = null, errorMessage = null) }
    }

    fun submitOrder() {
        val state = _checkoutState.value
        val items = cartItems.value
        if (items.isEmpty()) {
            _checkoutState.update { it.copy(errorMessage = "Your cart is empty.") }
            return
        }
        if (state.buyer.fullName.isBlank()) {
            _checkoutState.update { it.copy(errorMessage = "Please enter your full name.") }
            return
        }
        if (state.buyer.mobile.filter { it.isDigit() }.length < 10) {
            _checkoutState.update { it.copy(errorMessage = "Enter a valid Philippine mobile number (e.g. 0917 555 1234).") }
            return
        }
        if (_shippingOption.value != ShippingOption.DEALER_PICKUP &&
            (state.buyer.addressLine.isBlank() || state.buyer.city.isBlank())
        ) {
            _checkoutState.update { it.copy(errorMessage = "Please complete your delivery address and city/province.") }
            return
        }
        if (!state.ageConfirmed) {
            _checkoutState.update { it.copy(errorMessage = "Please confirm you are 18+ and accept the safety/legal terms.") }
            return
        }

        _checkoutState.update { it.copy(isSubmitting = true, errorMessage = null) }
        viewModelScope.launch {
            val receipt = NenzApi.submitCheckout(
                items = items,
                shipping = _shippingOption.value,
                payment = _paymentMethod.value,
                buyer = state.buyer,
            )
            repository.saveOrder(receipt)
            repository.clearCart()
            _checkoutState.update {
                it.copy(
                    isSubmitting = false,
                    latestReceipt = receipt,
                    ageConfirmed = false,
                )
            }
        }
    }

    class Factory(private val repository: NenzRepository) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return NenzViewModel(repository) as T
        }
    }
}
