import SwiftUI

struct AIModelDetailReplicateExampleSectionView: View {
    let example: AIModelReplicateExample

    @State
    private var selectedOutputIndex = 0

    var body: some View {
        let validOutputURLs = example.outputURLs.compactMap(sanitizedHTTPURL)

        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            Text("Example")
                .font(.headline)
                .foregroundStyle(.primary)

            VStack(alignment: .leading, spacing: DesignSystem.Spacing.md) {
                HStack(spacing: DesignSystem.Spacing.sm) {
                    if let status = example.status {
                        exampleBadge(text: status.capitalized, icon: "checkmark.seal")
                    }
                    if let createdAt = example.createdAt {
                        exampleBadge(text: createdAt.formatted(date: .abbreviated, time: .shortened), icon: "clock")
                    }
                }

                if !example.inputKeyValues.isEmpty {
                    keyValueBlock(title: "Input", rows: example.inputKeyValues)
                }

                if !example.metricsKeyValues.isEmpty {
                    keyValueBlock(title: "Metrics", rows: example.metricsKeyValues)
                }

                if !example.outputURLs.isEmpty {
                    VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
                        HStack {
                            Text("Output")
                                .font(.caption)
                                .foregroundStyle(.secondary)

                            Spacer()

                            if !validOutputURLs.isEmpty {
                                HStack(spacing: DesignSystem.Spacing.xs) {
                                    Button {
                                        selectedOutputIndex = max(selectedOutputIndex - 1, 0)
                                    } label: {
                                        Image(systemName: "chevron.left")
                                            .font(.caption.weight(.semibold))
                                    }
                                    .buttonStyle(.bordered)
                                    .disabled(selectedOutputIndex <= 0)

                                    Text("\(min(selectedOutputIndex + 1, validOutputURLs.count))/\(validOutputURLs.count)")
                                        .font(.caption)
                                        .foregroundStyle(.secondary)
                                        .frame(minWidth: 34)

                                    Button {
                                        selectedOutputIndex = min(selectedOutputIndex + 1, validOutputURLs.count - 1)
                                    } label: {
                                        Image(systemName: "chevron.right")
                                            .font(.caption.weight(.semibold))
                                    }
                                    .buttonStyle(.bordered)
                                    .disabled(selectedOutputIndex >= validOutputURLs.count - 1)
                                }
                            }
                        }

                        if !validOutputURLs.isEmpty {
                            ExampleOutputCard(url: validOutputURLs[min(selectedOutputIndex, validOutputURLs.count - 1)])
                        }
                    }
                }
            }
            .padding(DesignSystem.Spacing.md)
            .frame(maxWidth: .infinity, alignment: .leading)
            .background(DesignSystem.Colors.surfaceSecondary)
            .overlay(
                RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.card)
                    .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
            )
            .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.card))
        }
    }

    private func sanitizedHTTPURL(from rawValue: String) -> URL? {
        let trimmed = rawValue.trimmingCharacters(in: .whitespacesAndNewlines)
        guard !trimmed.isEmpty,
              let url = URL(string: trimmed),
              let scheme = url.scheme?.lowercased(),
              scheme == "http" || scheme == "https" else {
            return nil
        }
        return url
    }

    private func exampleBadge(text: String, icon: String) -> some View {
        HStack(spacing: DesignSystem.Spacing.xs) {
            Image(systemName: icon)
                .font(.caption)
            Text(text)
                .font(.caption)
                .lineLimit(1)
        }
        .foregroundStyle(.secondary)
        .padding(.horizontal, DesignSystem.Spacing.sm)
        .padding(.vertical, DesignSystem.Spacing.xs)
        .background(DesignSystem.Colors.surface)
        .overlay(
            RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.button)
                .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
        )
        .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.button))
    }

    private func keyValueBlock(title: String, rows: [AIModelKeyValue]) -> some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.xs) {
            Text(title)
                .font(.caption)
                .foregroundStyle(.secondary)

            LazyVGrid(
                columns: [GridItem(.flexible(), spacing: DesignSystem.Spacing.sm), GridItem(.flexible(), spacing: DesignSystem.Spacing.sm)],
                spacing: DesignSystem.Spacing.sm
            ) {
                ForEach(Array(rows.enumerated()), id: \.offset) { _, row in
                    VStack(alignment: .leading, spacing: 2) {
                        Text(row.key)
                            .font(.caption2)
                            .foregroundStyle(.secondary)
                            .lineLimit(1)
                        Text(row.value)
                            .font(.footnote)
                            .foregroundStyle(.primary)
                            .lineLimit(3)
                            .textSelection(.enabled)
                    }
                    .frame(maxWidth: .infinity, alignment: .leading)
                    .padding(DesignSystem.Spacing.sm)
                    .background(DesignSystem.Colors.surface)
                    .overlay(
                        RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.button)
                            .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
                    )
                    .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.button))
                }
            }
        }
    }
}

private struct ExampleOutputCard: View {
    let url: URL

    private var isImage: Bool {
        let ext = url.pathExtension.lowercased()
        return ["png", "jpg", "jpeg", "webp", "gif", "heic"].contains(ext)
    }

    var body: some View {
        VStack(alignment: .leading, spacing: DesignSystem.Spacing.sm) {
            if isImage {
                ZStack {
                    RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.card)
                        .fill(DesignSystem.Colors.surface)

                    AsyncImage(url: url) { phase in
                        switch phase {
                        case .success(let image):
                            image
                                .resizable()
                                .scaledToFit()
                                .frame(maxWidth: .infinity, maxHeight: 260)
                        default:
                            Image(systemName: "photo")
                                .font(.title3)
                                .foregroundStyle(.secondary)
                        }
                    }
                    .padding(DesignSystem.Spacing.xs)
                }
                .frame(maxWidth: .infinity)
                .frame(minHeight: 120, maxHeight: 280)
                .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.card))
                .overlay(
                    RoundedRectangle(cornerRadius: DesignSystem.CornerRadius.card)
                        .stroke(DesignSystem.Colors.borderSubtle, lineWidth: 1)
                )
            } else {
                HStack(spacing: DesignSystem.Spacing.sm) {
                    Image(systemName: "doc")
                        .font(.title3)
                        .foregroundStyle(.secondary)
                    Text(url.lastPathComponent)
                        .font(.footnote)
                        .foregroundStyle(.primary)
                        .lineLimit(2)
                }
                .frame(maxWidth: .infinity, alignment: .leading)
                .padding(DesignSystem.Spacing.md)
                .background(DesignSystem.Colors.surface)
                .clipShape(.rect(cornerRadius: DesignSystem.CornerRadius.card))
            }

            Link(destination: url) {
                Label("Open output", systemImage: "arrow.up.right.square")
                    .font(.footnote)
            }
        }
    }
}
