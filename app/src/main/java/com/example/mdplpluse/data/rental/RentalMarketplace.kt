package com.example.mdplpluse.data.rental

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.mdplpluse.ui.components.LiquidGlass
import com.example.mdplpluse.ui.theme.TextPrimary
import com.example.mdplpluse.ui.theme.TextSecondary
import com.example.mdplpluse.ui.theme.TrailOrange

enum class RentalCategory(val label: String) {
    GEAR_HIKING("Gear Hiking"),
    CAMERA_PHONE("Kamera & HP"),
    DRONE("Drone"),
    POWER_TECH("Power & Tech")
}

data class RentalVendor(
    val id: String,
    val name: String,
    val basecampArea: String,
    val category: RentalCategory,
    val pricePerDayIdr: Int,
    val whatsappNumber: String,
    val highlightItem: String
)

object RentalMarketplaceCatalog {
    val sampleVendors: List<RentalVendor> = listOf(
        RentalVendor(
            id = "rv_selo_1",
            name = "Basecamp Gear Selo",
            basecampArea = "Selo, Boyolali",
            category = RentalCategory.GEAR_HIKING,
            pricePerDayIdr = 65000,
            whatsappNumber = "6281200001122",
            highlightItem = "Tenda Ultralight 2P + Sleeping Bag"
        ),
        RentalVendor(
            id = "rv_dieng_2",
            name = "Nusantara Lens & Tech",
            basecampArea = "Wonosobo / Dieng",
            category = RentalCategory.CAMERA_PHONE,
            pricePerDayIdr = 120000,
            whatsappNumber = "6281200003344",
            highlightItem = "Action Cam 4K + Cold-Weather Battery"
        ),
        RentalVendor(
            id = "rv_malang_3",
            name = "Bromo Aerial Gear",
            basecampArea = "Tumpang, Malang",
            category = RentalCategory.DRONE,
            pricePerDayIdr = 250000,
            whatsappNumber = "6281200005566",
            highlightItem = "Mini Cine Drone + 3 Baterai"
        ),
        RentalVendor(
            id = "rv_power_4",
            name = "Summit Power Station",
            basecampArea = "Basecamp Umum",
            category = RentalCategory.POWER_TECH,
            pricePerDayIdr = 45000,
            whatsappNumber = "6281200007788",
            highlightItem = "Powerbank 20.000mAh + Solar Panel"
        )
    )

    fun buildWhatsAppBookingIntent(
        vendor: RentalVendor,
        mountainName: String
    ): Intent {
        val message = Uri.encode(
            "Halo ${vendor.name}, saya ingin booking sewa ${vendor.highlightItem} " +
                "untuk pendakian Gunung $mountainName via MDPL Pluse+."
        )
        return Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://wa.me/${vendor.whatsappNumber}?text=$message")
        )
    }
}

@Composable
fun RentalMarketplaceSheetContent(
    mountainName: String,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Rental Terdekat • $mountainName",
            style = MaterialTheme.typography.titleLarge,
            color = TextPrimary
        )
        RentalMarketplaceCatalog.sampleVendors.forEach { vendor ->
            LiquidGlass(
                cornerRadius = 20.dp,
                contentPadding = PaddingValues(14.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = vendor.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            text = "${vendor.category.label} • ${vendor.highlightItem}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextSecondary
                        )
                        Text(
                            text = "Rp ${vendor.pricePerDayIdr / 1000}rb / hari • ${vendor.basecampArea}",
                            style = MaterialTheme.typography.labelMedium,
                            color = TrailOrange
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            context.startActivity(
                                RentalMarketplaceCatalog.buildWhatsAppBookingIntent(vendor, mountainName)
                            )
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = TrailOrange,
                            contentColor = TextPrimary
                        )
                    ) {
                        Text("WA", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
    }
}
