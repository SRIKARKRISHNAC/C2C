package com.c2c.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.c2c.model.Post
import com.c2c.repository.CloudflareStorageRepository
import com.c2c.repository.PostRepository
import com.c2c.repository.StorageRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PostViewModel(
    private val repository: PostRepository,
    private val storageRepository: StorageRepository = CloudflareStorageRepository()
) : ViewModel() {
    val homeFeed: StateFlow<List<Post>> = repository.homeFeed
    val userPosts: StateFlow<List<Post>> = repository.userPosts
    val reelsFeed: StateFlow<List<Post>> = repository.reelsFeed
    val followingFeed: StateFlow<List<Post>> = repository.followingFeed
    val trendingFeed: StateFlow<List<Post>> = repository.trendingFeed

    private val _selectedTab = MutableStateFlow(0) // 0: For You (ML), 1: Following, 2: Trending
    val selectedTab: StateFlow<Int> = _selectedTab.asStateFlow()

    init {
        refreshFeed()
    }

    fun setFeedTab(tabIndex: Int) {
        _selectedTab.value = tabIndex
    }

    fun refreshFeed() {
        repository.refreshFeed()
    }

    fun createPost(post: Post, onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            repository.createPost(post).onSuccess {
                onSuccess()
                repository.recordInteraction(post.category)
            }.onFailure {
                onError(it.message ?: "Failed to create post")
            }
        }
    }

    fun uploadMediaAndCreatePost(
        post: Post,
        mediaBytes: ByteArray,
        isVideo: Boolean,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val bucket = if (isVideo) "reels" else "posts"
            val extension = if (isVideo) "mp4" else "jpg"
            val path = "${post.authorId}_${System.currentTimeMillis()}.$extension"

            val uploadResult = storageRepository.uploadFile(bucket, path, mediaBytes)
            val publicUrl = uploadResult.getOrNull()

            val mediaUrlsList = mutableListOf<String>()
            if (!publicUrl.isNullOrBlank() && !publicUrl.contains("unsplash")) {
                mediaUrlsList.add(publicUrl)
            }
            if (post.mediaUrls.isNotEmpty() && post.mediaUrls.first().isNotBlank() && !mediaUrlsList.contains(post.mediaUrls.first())) {
                mediaUrlsList.add(post.mediaUrls.first())
            }
            if (mediaUrlsList.isEmpty()) {
                mediaUrlsList.add("https://picsum.photos/seed/${path.hashCode()}/800/800")
            }

            val finalPost = post.copy(mediaUrls = mediaUrlsList)
            repository.createPost(finalPost).onSuccess {
                onSuccess()
                repository.recordInteraction(finalPost.category)
            }.onFailure {
                onError(it.message ?: "Failed to create post")
            }
        }
    }

    fun likePost(post: Post) {
        viewModelScope.launch {
            repository.likePost(post.id)
            repository.recordInteraction(post.category)
        }
    }

    fun unlikePost(postId: String) {
        viewModelScope.launch {
            repository.unlikePost(postId)
        }
    }

    fun savePost(post: Post) {
        viewModelScope.launch {
            repository.savePost(post.id)
            repository.recordInteraction(post.category)
        }
    }

    fun recordDwellTime(post: Post, watchTimeMs: Long, durationMs: Long = 5000L) {
        repository.recordDwellTime(post, watchTimeMs, durationMs)
    }
}
