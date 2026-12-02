package com.dylanxy.courses.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.dylanxy.courses.R
import com.dylanxy.courses.data.DataSource
import com.dylanxy.courses.model.Topic
import com.dylanxy.courses.ui.theme.CoursesTheme

/**
 * 应用主界面：顶部标题栏 + 两列分类卡片网格。
 */
@OptIn(ExperimentalMaterial3Api::class) // CenterAlignedTopAppBar 目前仍是实验性 API
@Composable
fun CoursesApp() {
    // 数据源：分类列表（名称、课程数、图片）
    val topics = DataSource.topics

    // Scaffold 统一提供顶部栏和内边距；
    // edge-to-edge 下状态栏的避让由 TopAppBar 自动处理
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold
                    )
                }
            )
        }
    ) { innerPadding ->
        // 固定两列的网格；contentPadding 负责网格整体边缘留白，
        // 每个 item 再各自加 8dp padding，卡片之间就有 16dp 的间隙
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(8.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // items 是 LazyGridScope 的扩展函数，自动按 topics 数量生成 item
            items(topics) { topic ->
                CourseCard(
                    topic = topic,
                    modifier = Modifier.padding(8.dp)
                )
            }
        }
    }
}

/**
 * 单个分类卡片：左侧分类图片，右侧分类名和课程数量。
 *
 * @param topic 要展示的分类数据
 * @param modifier 外部传入的修饰符（这里用于控制卡片间距）
 */
@Composable
fun CourseCard(topic: Topic, modifier: Modifier = Modifier) {
    Card(
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
    ) {
        // 文字在卡片内垂直居中，图片与文字视觉上更平衡
        Row(verticalAlignment = Alignment.CenterVertically) {
            // 分类缩略图：纯装饰图片，contentDescription 置空，
            // 无障碍阅读时只读分类名即可。
            // 尺寸从 68dp 收到 52dp，把宽度让给文字列，
            // 避免窄屏（约 354dp 宽）上 "Photography" 之类的长名称被截断
            Image(
                painter = painterResource(topic.imageResourceId),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(52.dp)
            )
            Column {
                // 分类名称，如 "Architecture"。
                // 限制单行 + 省略号：名称长短不再影响卡片高度，
                // 同一行的两张卡片因此能严格对齐
                Text(
                    text = stringResource(topic.name),
                    style = MaterialTheme.typography.bodyMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(
                        top = 12.dp,
                        start = 6.dp,
                        end = 6.dp,
                        bottom = 4.dp
                    )
                )
                // 课程数量行：麦穗图标 + 数量，与上方分类名左对齐
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 6.dp, end = 6.dp, bottom = 12.dp)
                ) {
                    // ic_grain 只是装饰图标，数量信息由后面的数字文本承担，
                    // 因此 contentDescription 置空，避免读屏重复播报
                    Icon(
                        painter = painterResource(R.drawable.ic_grain),
                        contentDescription = null
                    )
                    Text(
                        text = topic.courseCount.toString(),
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        modifier = Modifier.padding(start = 4.dp)
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CoursesAppPreview() {
    CoursesTheme {
        CoursesApp()
    }
}

@Preview(showBackground = true)
@Composable
private fun CourseCardPreview() {
    CoursesTheme {
        CourseCard(
            topic = DataSource.topics.first(),
            modifier = Modifier.padding(8.dp)
        )
    }
}
