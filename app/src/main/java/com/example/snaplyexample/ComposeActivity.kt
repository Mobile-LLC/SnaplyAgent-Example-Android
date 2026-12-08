package com.example.snaplyexample

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.snaply.agent.compose.snaplyRedact

/**
 * A screen drawn with Jetpack Compose. The `agent-compose` add-on gives it `Modifier.snaplyRedact()`:
 * support sees a box where the marked composable stands. Snaply itself was started in [MainActivity].
 */
class ComposeActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Column(Modifier.padding(24.dp)) {
                    Text("Order #20481 — payment failed")
                    // Put snaplyRedact() first: the box covers what comes after it in the chain.
                    Text("Card 4242 4242 4242 4242", modifier = Modifier.snaplyRedact().padding(top = 16.dp))
                    Text("Deliver to: 12 Rue Example", modifier = Modifier.snaplyRedact(label = "ADDRESS").padding(top = 16.dp))
                }
            }
        }
    }
}
