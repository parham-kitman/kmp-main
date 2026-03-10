import SwiftUI

enum DesignSystem {
    enum Colors {
        static let accent = Color("DSAccent")
        static let success = Color("DSSuccess")
        static let warning = Color("DSWarning")
        static let error = Color("DSError")
        static let info = Color("DSInfo")
        static let surface = Color("DSSurface")
        static let surfaceSecondary = Color("DSSurfaceSecondary")
        static let borderSubtle = Color("DSBorderSubtle")
    }

    enum Spacing {
        static let xs: CGFloat = 4
        static let sm: CGFloat = 8
        static let md: CGFloat = 12
        static let lg: CGFloat = 16
    }

    enum CornerRadius {
        static let button: CGFloat = 6
        static let card: CGFloat = 8
    }

    enum IconSize {
        static let state: CGFloat = 28
    }

    enum Layout {
        static let minimumTapTarget: CGFloat = 44
    }
}
