import Foundation

extension Int {
    var compactAbbreviated: String {
        if self >= 1_000_000_000 {
            return String(format: "%.1fB", Double(self) / 1_000_000_000).replacingOccurrences(of: ".0", with: "")
        }
        if self >= 1_000_000 {
            return String(format: "%.1fM", Double(self) / 1_000_000).replacingOccurrences(of: ".0", with: "")
        }
        if self >= 1_000 {
            return String(format: "%.1fK", Double(self) / 1_000).replacingOccurrences(of: ".0", with: "")
        }
        return String(self)
    }
}
