package kz.kbtu.tableview

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import kz.kbtu.tableview.presentation.navigation.TableViewNavHost
import kz.kbtu.tableview.presentation.theme.TableViewTheme
import org.koin.compose.KoinContext

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(TAG, "onCreate (${this.hashCode()}) savedInstanceState=${savedInstanceState != null}")
        enableEdgeToEdge()
        setContent {
            KoinContext {
                TableViewTheme {
                    TableViewNavHost()
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume")
    }

    override fun onPause() {
        Log.d(TAG, "onPause")
        super.onPause()
    }

    override fun onStop() {
        Log.d(TAG, "onStop")
        super.onStop()
    }

    override fun onDestroy() {
        Log.d(TAG, "onDestroy (${this.hashCode()}) isChangingConfigurations=$isChangingConfigurations")
        super.onDestroy()
    }

    private companion object {
        const val TAG = "MainActivity"
    }
}
