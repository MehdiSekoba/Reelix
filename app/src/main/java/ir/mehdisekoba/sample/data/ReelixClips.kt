package ir.mehdisekoba.sample.data

import androidx.media3.common.MediaItem

/** A single sample video and its matching poster image. */
data class ReelixClip(
    val id: String,
    val title: String,
    val videoUrl: String,
    val thumbnailUrl: String,
) {

    val mediaItem: MediaItem
        get() = MediaItem.Builder()
            .setMediaId("reelix-sample-$id")
            .setUri(videoUrl)
            .build()
}

/** The 14 poster/video pairs supplied for this sample project. */
object ReelixClips {
    val all: List<ReelixClip> = listOf(
        ReelixClip(
            id = "01",
            title = "Sample video 01",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/yNOCPAVOdfIU.webp",
            videoUrl = "https://patrins.me/v/OvS1rtIh_bc4-vFXeDl2b9-tUpaeQXkmrhq5LOUtOEM.mp4",
        ),
        ReelixClip(
            id = "02",
            title = "Sample video 02",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/YB8RZDQM7nxc.webp",
            videoUrl = "https://patrins.me/v/UA66wc_F9hu4uA-C257UcoJ2hLTp8cuRd4biEcJA4sA.mp4",
        ),
        ReelixClip(
            id = "03",
            title = "Sample video 03",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/aSURizl8O17n.webp",
            videoUrl = "https://patrins.me/v/UvJ-6j-GkWhfLJKx69xuqCduC2XiD3ZhdO77qzDfmUo.mp4",
        ),
        ReelixClip(
            id = "04",
            title = "Sample video 04",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/uWOSSLl48sTB.webp",
            videoUrl = "https://patrins.me/v/cgLiwNPOl3NuaT3U35lQYwGeuaFjA_zLjDLZhMhghVU.mp4",
        ),
        ReelixClip(
            id = "05",
            title = "Sample video 05",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/t0ZWXKRTYxa0.webp",
            videoUrl = "https://patrins.me/v/R0Ctep95CVIvB9TBkPYAKJwcdY1NMf8SB10-iGEP5UE.mp4",
        ),
        ReelixClip(
            id = "06",
            title = "Sample video 06",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/T1D99SeR9cDb.webp",
            videoUrl = "https://patrins.me/v/kz_xGZggrymFU2SxDGwgp6OsCNNEocysd60Hf9jjmN0.mp4",
        ),
        ReelixClip(
            id = "07",
            title = "Sample video 07",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/cmx66FxMkLGS.webp",
            videoUrl = "https://patrins.me/v/f-s6mqkBdc3cjJTxCrEyMT49guaWdvFxRZJaz5_hM1E.mp4",
        ),
        ReelixClip(
            id = "08",
            title = "Sample video 08",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/sMJDyyrGkqUG.webp",
            videoUrl = "https://patrins.me/v/YleOjbjvIoXk8CKzltHHuyd71iTSJmW2RapDgRiLvMI.mp4",
        ),
        ReelixClip(
            id = "09",
            title = "Sample video 09",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/uN5Tr2hVfHvO.webp",
            videoUrl = "https://patrins.me/v/Q1S7onqydnpUEtux9-uZdjr7JskxgqrU-oEogyMrxXo.mp4",
        ),
        ReelixClip(
            id = "10",
            title = "Sample video 10",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/5RKxZILHXCxX.webp",
            videoUrl = "https://patrins.me/v/bymBcdapEjgu81Zel04KCbk8A8e1NIf74YZ804tCWto.mp4",
        ),
        ReelixClip(
            id = "11",
            title = "Sample video 11",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/Ga5FxYaAfxGF.webp",
            videoUrl = "https://patrins.me/v/ScIoMjTGeEsak30YHgU4tnPb3NU_ZelnLI1VovBWNP8.mp4",
        ),
        ReelixClip(
            id = "12",
            title = "Sample video 12",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/1pKRYAWfKwQP.webp",
            videoUrl = "https://patrins.me/v/R0xVGBXElPR_UE9U7LUA1-x97h7ShBiEDFfeQrdtKaA.mp4",
        ),
        ReelixClip(
            id = "13",
            title = "Sample video 13",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/o7eQKJgoiQz1.webp",
            videoUrl = "https://patrins.me/v/Sv77KWEdrsytagbhea_i6HC2aAh1wIMV24jKe-hQBGs.mp4",
        ),
        ReelixClip(
            id = "14",
            title = "Sample video 14",
            thumbnailUrl = "https://files.openimgcdn.com/2026/12/21/NR0uBFk2MfCP.webp",
            videoUrl = "https://patrins.me/v/dM8M1_jepJdjDtPgmjLSGePZEzkKOcqfb_jaK5DBGFU.mp4",
        ),
    )
}
