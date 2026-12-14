using AppPassDoCuSinhVien_API.Data;
using AppPassDoCuSinhVien_API.Models;
using Microsoft.AspNetCore.Mvc;

namespace AppPassDoCuSinhVien_API.Controllers;

[ApiController]
[Route("api/[controller]")]
public class TinDangController : ControllerBase
{
    private readonly SqlDbHelper _db;

    public TinDangController(SqlDbHelper db)
    {
        _db = db;
    }

    [HttpGet]
    public async Task<IActionResult> GetAll([FromQuery] int top = 100)
    {
        var items = await _db.GetLatestListingsAsync(top);
        return Ok(new { total = items.Count, items });
    }

    [HttpGet("health")]
    public async Task<IActionResult> Health()
    {
        await _db.TestConnectionAsync();
        return Ok(new { status = "Connected", server = ".\\MSSQLSERVER02", database = "dbPassDoCuSinhVien" });
    }

    [HttpPost("donle")]
    public async Task<IActionResult> UpsertSingle([FromBody] ListingSyncRequest req)
    {
        req.ListingType = "SINGLE";
        var res = await _db.UpsertListingAsync(req);
        return Ok(res);
    }

    [HttpPost("combo")]
    public async Task<IActionResult> UpsertCombo([FromBody] ListingSyncRequest req)
    {
        req.ListingType = "COMBO";
        var res = await _db.UpsertListingAsync(req);
        return Ok(res);
    }

    [HttpPut("{id}")]
    public async Task<IActionResult> Update(string id, [FromBody] ListingSyncRequest req)
    {
        req.Id = id;
        var res = await _db.UpsertListingAsync(req);
        return Ok(res);
    }

    [HttpPost("batch")]
    public async Task<IActionResult> SyncBatch([FromBody] List<ListingSyncRequest> items)
    {
        int synced = 0;
        foreach (var item in items)
        {
            item.WriteNotification = false;
            await _db.UpsertListingAsync(item);
            synced++;
        }
        return Ok(new { ok = true, synced });
    }

    [HttpPatch("{id}/trangthai")]
    public async Task<IActionResult> UpdateStatus(string id, [FromBody] StatusUpdateRequest req)
    {
        var updated = await _db.UpdateStatusAsync(id, req);
        return updated ? Ok(new { ok = true, id, status = req.Status }) : NotFound(new { ok = false, id });
    }

    [HttpDelete("{id}")]
    public async Task<IActionResult> Delete(string id)
    {
        var deleted = await _db.DeleteListingAsync(id);
        return deleted ? Ok(new { ok = true, id }) : NotFound(new { ok = false, id });
    }
}
