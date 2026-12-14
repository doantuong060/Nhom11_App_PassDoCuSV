namespace AppPassDoCuSinhVien_API.Models;

public class UserSyncDto
{
    public string Id { get; set; } = "";
    public string Email { get; set; } = "";
    public string FullName { get; set; } = "";
    public string Nickname { get; set; } = "";
    public string StudentId { get; set; } = "";
    public string University { get; set; } = "";
    public string CampusId { get; set; } = "campus_bk";
    public string Faculty { get; set; } = "";
    public string Batch { get; set; } = "";
    public string Bio { get; set; } = "";
    public string PreferredAddress { get; set; } = "";
    public string Phone { get; set; } = "";
    public string AvatarResName { get; set; } = "anh_dai_dien_minh_anh";
    public string? AvatarUri { get; set; }
    public string VerificationStatus { get; set; } = "PENDING";
    public bool IsAdmin { get; set; }
}

public class ComboItemSyncDto
{
    public string ItemTitle { get; set; } = "";
    public string ItemCondition { get; set; } = "Tốt";
    public string ImageResName { get; set; } = "img_product_giai_tich";
    public string? ImageUri { get; set; }
    public long EstimatedPrice { get; set; }
    public int SortOrder { get; set; }
}

public class ListingSyncRequest
{
    public string Id { get; set; } = "";
    public string SellerId { get; set; } = "u_minhanh";
    public UserSyncDto? Seller { get; set; }
    public string CategoryId { get; set; } = "books";
    public string CampusId { get; set; } = "campus_bk";
    public string HubName { get; set; } = "";
    public string ListingType { get; set; } = "SINGLE";
    public string Title { get; set; } = "";
    public string NormalizedTitle { get; set; } = "";
    public string Description { get; set; } = "";
    public string Condition { get; set; } = "Tốt";
    public long Price { get; set; }
    public long? OriginalPrice { get; set; }
    public int? DiscountPercent { get; set; }
    public bool IsFree { get; set; }
    public string Status { get; set; } = "PENDING";
    public string? RevisionNote { get; set; }
    public bool AiFlagged { get; set; }
    public string? AiFlagReason { get; set; }
    public int ViewCount { get; set; }
    public int SaveCount { get; set; }
    public string MeetingSpotsCsv { get; set; } = "";
    public string AvailableTimesCsv { get; set; } = "";
    public string PrimaryImageResName { get; set; } = "img_product_giai_tich";
    public string? PrimaryImageUri { get; set; }
    public string GalleryImagesCsv { get; set; } = "";
    public string SpecsText { get; set; } = "";
    public long CreatedAtMillis { get; set; }
    public string TimeAgoLabel { get; set; } = "Vừa đăng";
    public List<ComboItemSyncDto> ComboItems { get; set; } = new();
    public bool WriteNotification { get; set; } = true;
}

public class StatusUpdateRequest
{
    public string Status { get; set; } = "ACTIVE";
    public string? Note { get; set; }
    public bool ByAdmin { get; set; }
    public string? ListingTitle { get; set; }
    public string? ListingType { get; set; }
}
