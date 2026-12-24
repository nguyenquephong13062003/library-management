-- Gives every line the same shape: container.name, and message for lines that were not JSON.
function normalize(_, timestamp, record)
  local tag = record["attrs"] and record["attrs"]["tag"] or ""
  record["container"] = { name = (string.gsub(tag, "^app/", "")) }
  record["attrs"] = nil
  record["stream"] = nil
  record["time"] = nil

  if type(record["log"]) == "string" then
    record["message"] = (string.gsub(record["log"], "%s+$", ""))
    record["log"] = nil
    record["service"] = { name = string.match(record["container"]["name"], "^library%-(.+)%-%d+$") }
  end
  return 2, timestamp, record
end
