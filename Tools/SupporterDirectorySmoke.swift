import Foundation

@main struct SupporterDirectorySmoke {
    @MainActor static func main() throws {
        let root = URL(fileURLWithPath: FileManager.default.currentDirectoryPath)
        let data = try Data(contentsOf: root.appendingPathComponent("App/Support/supporters.json"))
        let directory = try SupporterDirectory.decode(data)
        precondition(directory.appContributors.map(\.name).prefix(4) == ["yiquchangge1", "武汉", "Boos4721", "扫毒单位"])
        precondition(directory.appContributors.first { $0.name == "武汉" }?.github == "yuliang-shuji")
        for login in ["ZaNgVVB", "Margele"] {
            precondition(directory.appContributors.filter { $0.github == login }.count == 1)
        }
        precondition(directory.product == "DriveCast")
        precondition(directory.supporters.isEmpty, "Do not import another project's donor records")
        precondition(directory.revision == 2026121601)
        precondition(SupporterDirectoryStore.publishedURL.host == "raw.githubusercontent.com")
        precondition(SupporterDirectoryStore.publishedURL.path.hasPrefix("/CyrinZhou/DriveCast/"))
        var object = try JSONSerialization.jsonObject(with: data) as! [String: Any]
        let people: [[String: Any]] = [
            ["id": "fixture-a", "name": "Test supporter", "color": "gold"],
            ["id": "fixture-b", "name": "Anonymous", "color": "standard"]
        ]
        object["supporters"] = people
        object["ember_supporter_ids"] = ["fixture-a"]
        let fixture = try SupporterDirectory.decode(JSONSerialization.data(withJSONObject: object))
        precondition(people.allSatisfy { Set($0.keys) == ["id", "name", "color"] }, "Public records must not contain payment evidence or amounts")
        precondition(!String(decoding: data, as: UTF8.self).contains("amount"))
        let ember = fixture.supporters.filter { fixture.displayTier(for: $0) == 6 }
        precondition(ember.count == 1 && ember.allSatisfy { $0.color == .gold })
        let legacy = try JSONDecoder().decode(LegacyDirectory.self, from: JSONSerialization.data(withJSONObject: object))
        let legacyGoldIDs = Set(legacy.supporters.filter { $0.color == .gold }.map(\.id))
        precondition(legacy.supporters.count == people.count && Set(ember.map(\.id)).isSubset(of: legacyGoldIDs))
        let styleIDs = object.removeValue(forKey: "ember_supporter_ids")
        let withoutStyles = try SupporterDirectory.decode(JSONSerialization.data(withJSONObject: object))
        precondition(withoutStyles.supporters.allSatisfy { withoutStyles.displayTier(for: $0) <= 5 })
        object["ember_supporter_ids"] = styleIDs

        object["future_optional_field"] = "ignored"
        _ = try SupporterDirectory.decode(JSONSerialization.data(withJSONObject: object))
        object["supporters"] = people + [people[0]]
        do { _ = try SupporterDirectory.decode(JSONSerialization.data(withJSONObject: object)); fatalError("Accepted duplicate identifiers") }
        catch SupporterDirectory.DirectoryError.invalid { }
        object["supporters"] = people
        object["product"] = "OtherProduct"
        do { _ = try SupporterDirectory.decode(JSONSerialization.data(withJSONObject: object)); fatalError("Accepted another product's supporters") }
        catch SupporterDirectory.DirectoryError.invalid { }
        object["product"] = "DriveCast"
        object["schema_version"] = 1
        do { _ = try SupporterDirectory.decode(JSONSerialization.data(withJSONObject: object)); fatalError("Accepted legacy monetary schema") }
        catch SupporterDirectory.DirectoryError.invalid { }
        print("Supporter directory: public fields, colors, duplicate handling and schema compatibility passed.")
    }
}

private struct LegacyDirectory: Decodable {
    struct Supporter: Decodable {
        enum Color: String, Decodable { case standard, green, blue, purple, gold }
        let id: String
        let name: String
        let color: Color
    }
    let supporters: [Supporter]
}
